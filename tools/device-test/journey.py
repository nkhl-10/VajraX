#!/usr/bin/env python3
"""End-to-end user journey on a real device or emulator, black-box (adb + uiautomator).

A scripted first-time user, then a Robo-style monkey run. Every step checks for crashes and ANRs,
runs an accessibility check (labels, 48 dp touch targets) and saves a screenshot.

  VXD_SERIAL=<adb serial> python3 journey.py path/to/androidApp-debug.apk

Use a DEBUG build (Google test ads). It uninstalls the app first: all VAJRAX data on that device
is erased. Screenshots and report: $VXD_OUT (default ./out).
"""
import os
import re
import sys
import time

import vxd

RESULTS = []
A11Y = {}


def log(ok, step, detail=""):
    RESULTS.append((ok, step, detail))
    print(("PASS " if ok else "FAIL ") + step + (f"  ({detail})" if detail else ""), flush=True)


def wait_for(query, timeout=12.0):
    end = time.time() + timeout
    while time.time() < end:
        n = vxd.find(query)
        if n:
            return n
        time.sleep(0.7)
    return None


def focus():
    out = vxd.adb("shell", "dumpsys", "window")
    m = re.search(r"mCurrentFocus=Window\{\S+ \S+ ([^}]+)\}", out)
    return m.group(1) if m else ""


def swipe_up(times=1):
    for _ in range(times):
        vxd.adb("shell", "input", "swipe", "360", "1300", "360", "400", "400")
        time.sleep(0.9)


def text_in(query):
    vxd.adb("shell", "input", "text", query.replace(" ", "%s"))
    vxd.adb("shell", "input", "keyevent", "111")  # close the keyboard
    time.sleep(0.8)


def screen(name):
    """Screenshot + accessibility check + crash check for the current screen."""
    vxd.shot(name)
    issues = vxd.a11y()
    if issues:
        A11Y[name] = issues
    crashes = vxd.crashes()
    if crashes:
        log(False, f"no crash at {name}", crashes[0])
        return False
    return True


def tap(query, wait=1.5):
    n = wait_for(query)
    if not n:
        print(f"     (tap target not found: {query!r})", flush=True)
        return False
    vxd.tap_node(n)
    time.sleep(wait)
    return True


def step(name, ok, detail=""):
    log(bool(ok), name, detail)
    return bool(ok)


def painted_rows(png_path, top, bottom, x1, x2):
    """Rows between top and bottom (px) whose pixels are not all the screen background.

    The AdMob banner is an AndroidView that never shows up in the accessibility tree, so it is
    found in the screenshot instead: the band of painted rows between two known elements.
    """
    from PIL import Image  # only this check needs Pillow
    im = Image.open(png_path).convert("RGB")
    bg = im.getpixel((2, top + 2))
    rows = []
    for y in range(top, bottom):
        if any(max(abs(a - b) for a, b in zip(im.getpixel((x, y)), bg)) > 12 for x in range(x1, x2, 6)):
            rows.append(y)
    return rows


def reminder_actions():
    out = vxd.adb("shell", "dumpsys", "notification", "--noredact")
    block = out[out.find("pkg=" + vxd.PKG):]
    block = block[:block.find("NotificationRecord(", 10)] if "NotificationRecord(" in block[10:] else block
    return re.findall(r'\[\d\] "([^"]+)"', block), re.findall(r"android\.title=String \(([^)]*)\)", block)[:1]


def journey(apk):
    vxd.adb("uninstall", vxd.PKG, check=False)
    step("install", "Success" in vxd.adb("install", "-r", apk))
    vxd.adb("logcat", "-c")
    vxd.adb("shell", "am", "start", "-n", f"{vxd.PKG}/.MainActivity")

    # Welcome
    step("welcome shows Get started", wait_for("Get started", 20))
    step("welcome names ads and crash reports", wait_for("Free with ads"))
    screen("01-welcome")
    tap("Get started", 2)

    # Onboarding: name and goals
    step("step 2: about you", wait_for("What do you want to improve?"))
    tap("Your name (optional)", 1)
    text_in("Asha")
    tap("Better mornings", 0.6)
    screen("02-about")
    tap("Continue", 2)

    # Your day + reminder privacy
    step("step 3: reminder choices use one wording", wait_for("Hide habit names") and wait_for("Show habit names"))
    screen("03-your-day")
    tap("Continue", 2.5)

    # Routine picker
    step("step 4: choose your routine", wait_for("Choose your routine"))
    tap("Themed plans", 1.5)
    step("themed plans are explained", wait_for("Full-day plans built around one goal"))
    screen("04-themed-plans")
    tap("Templates", 1.2)
    tap("Use Morning Discipline", 3)

    # Customize
    step("customize shows the wellness note", wait_for("General wellness ideas"))
    screen("05-customize")
    tap("Start my routine", 4)

    # Today
    step("lands on Today", wait_for("Edit routine", 15))
    if vxd.find("Start today"):
        tap("Start today", 3)
    step("Today opens as a list (dial is opt-in)", wait_for("Show as dial"))
    step("Add habit is visible on Today (header button)", wait_for("Add habit"))
    time.sleep(8)  # banner and rewarded ad load
    screen("06-today")
    ns = vxd.nodes()
    header = vxd.find("Edit routine", ns)
    card_bottom = max((n["bounds"][3] for n in ns if n["clickable"] and n["bounds"][3] < header["bounds"][1]), default=0)
    d = vxd.density()
    rows = painted_rows(os.path.join(vxd.OUT, "06-today.png"), card_bottom + int(8 * d), header["bounds"][1] - 2, 40, 680)
    # The card's own bottom edge and shadow are painted too; the banner is the tallest painted band.
    bands, start = [], None
    for y in range(card_bottom, header["bounds"][1] + 1):
        if y in rows and start is None:
            start = y
        if (y not in rows or y == header["bounds"][1]) and start is not None:
            bands.append((start, y))
            start = None
    band = max(bands, key=lambda b: b[1] - b[0], default=None)
    if band and (band[1] - band[0]) / d >= 40:
        above = (band[0] - card_bottom) / d
        below = (header["bounds"][1] - band[1]) / d
        step("banner shown on Today", True, f"{(band[1] - band[0]) / d:.0f} dp tall")
        step("banner keeps >= 24 dp from the button above and the habits below",
             above >= 24 and below >= 24, f"{above:.0f} dp above, {below:.0f} dp below")
    else:
        step("banner shown on Today", False, "no banner band: offline or no fill")
    offer = vxd.find("Ad-free day", ns)
    box = vxd.find("Add a habit", ns)
    if offer and box:
        step("Ad-free day offer sits at the end of the list", offer["bounds"][1] > box["bounds"][1])

    # Check-in with undo
    if tap("Mark done", 0.3):
        step("check-in shows Undo", wait_for("Undo", 3))
        screen("07-checked-in")
    time.sleep(4)

    # Add a habit from Today
    tap("Add habit", 2.5)
    step("Add habit opens the new-habit sheet", wait_for("New habit"))
    tap("e.g. Read 10 pages", 1)
    text_in("Read 10 pages")
    swipe_up(2)
    screen("08-new-habit")
    tap("Add habit", 2)
    step("new habit is in My routine", wait_for("Read 10 pages"))
    vxd.adb("shell", "input", "keyevent", "4")
    time.sleep(1.5)

    # Reminders, while "Read 10 pages" (added today) is open: one test reminder per privacy mode
    tap("Profile", 2)
    swipe_up(2)
    tap("Notifications", 2)
    tap("Hide habit names", 1)
    tap("Send a test reminder", 3)
    actions, title = reminder_actions()
    step("hidden names: names hidden, Snooze but no Done (Done would complete an unseen habit)",
         title == ["VAJRAX"] and "Done" not in actions and any("Snooze" in a for a in actions), f"{title} {actions}")
    tap("Show habit names", 1)
    tap("Send a test reminder", 3)
    actions, title = reminder_actions()
    step("shown names: habit name with Done and Snooze",
         title != ["VAJRAX"] and "Done" in actions and any("Snooze" in a for a in actions), f"{title} {actions}")
    screen("09-notifications")
    vxd.adb("shell", "input", "keyevent", "4")
    time.sleep(1)

    # Calendar, Report
    tap("Calendar", 2.5)
    step("Calendar opens", wait_for("Week"))
    screen("10-calendar")
    tap("Report", 3)
    time.sleep(4)
    screen("11-report")
    ns = vxd.nodes()
    switch = vxd.find("This month", ns)
    first = vxd.find("Overall completion", ns)
    if switch and first:
        rows = painted_rows(os.path.join(vxd.OUT, "11-report.png"), switch["bounds"][3] + 30, first["bounds"][1] - 40, 40, 680)
        step("Report banner pinned under the header", len(rows) / vxd.density() >= 40, f"{len(rows) / vxd.density():.0f} dp painted")

    # Discover: a routine started there is a break; the full-screen ad shows at most once in 6 hours
    tap("Discover", 2)
    tap("Use Deep Work Block", 3)
    tap("Switch to this routine", 1.5)
    tap("Switch", 6)
    shown = "AdActivity" in focus()
    step("break ad after starting a routine from Discover", shown, focus())
    if shown:
        screen("12-break-ad")
        tap("Close", 2)
    tap("Discover", 2)
    tap("Use Morning Discipline", 3)
    tap("Switch to this routine", 1.5)
    tap("Switch", 6)
    step("no second break ad within 6 hours", "MainActivity" in focus(), focus())


    # Terms: offline wording
    tap("Profile", 2)
    swipe_up(4)
    tap("Terms of use", 2)
    texts = ""
    for _ in range(5):
        texts += " ".join(vxd.label(n) for n in vxd.nodes())
        swipe_up()
    step("Terms say the app has no accounts", "has no accounts" in texts)
    step("Terms don't promise server backup", "password" not in texts.lower() and "backed up on our server" not in texts)
    vxd.adb("shell", "input", "keyevent", "4")
    time.sleep(1)

    # Robo-style stress run
    vxd.adb("logcat", "-c")
    wifi_before = vxd.adb("shell", "settings", "get", "global", "wifi_on").strip()
    # Taps and in-app keys only: random swipes can pull down the system shade and change settings.
    out = vxd.adb("shell", "monkey", "-p", vxd.PKG, "--pct-touch", "85", "--pct-motion", "0",
                  "--pct-pinchzoom", "0", "--pct-trackball", "0", "--pct-rotation", "0", "--pct-flip", "0",
                  "--pct-nav", "5", "--pct-majornav", "5", "--pct-appswitch", "5", "--pct-syskeys", "0",
                  "--pct-anyevent", "0", "--throttle", "200", "-s", "4242", "-v", "2000", check=False)
    if vxd.adb("shell", "settings", "get", "global", "wifi_on").strip() != wifi_before:
        vxd.adb("shell", "svc", "wifi", "enable" if wifi_before == "1" else "disable")
        log(False, "monkey left Wi-Fi as it was", "restored")
    injected = re.search(r"Events injected: (\d+)", out)
    step("monkey: 2000 random events without a crash or ANR",
         injected and not vxd.crashes() and "NOT RESPONDING" not in out, injected.group(0) if injected else out[-200:])


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(2)
    journey(sys.argv[1])
    print("\n=== accessibility (Play pre-launch style) ===")
    for name, issues in A11Y.items():
        for i in issues:
            print(f"{name}: {i}")
    failed = [r for r in RESULTS if not r[0]]
    print(f"\n{len(RESULTS) - len(failed)} passed, {len(failed)} failed; screenshots in {os.path.abspath(vxd.OUT)}")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
