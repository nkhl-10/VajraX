#!/usr/bin/env python3
"""End-to-end user journey on a real device or emulator, black-box (adb + uiautomator).

A scripted first-time user, then a Robo-style monkey run. Every step checks for crashes and ANRs,
runs an accessibility check (labels, 48 dp touch targets) and saves a screenshot.

  VXD_SERIAL=<adb serial> python3 journey.py path/to/androidApp-debug.apk

Use a DEBUG build (Google test ads); a release build is refused, because taps on real ads are
invalid traffic. It uninstalls the app first: all VAJRAX data on that device is erased, so
VXD_SERIAL is required. Needs internet (ads) and Pillow. Taps are limited to VAJRAX's own screens.
The monkey run sends taps and in-app keys only (no swipes), so it never opens the system shade;
sending feedback needs a typed e-mail address and message, which random taps are very
unlikely (not certain) to produce. Screenshots: $VXD_OUT (default ./out).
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
    """The resumed activity (an ad's AdActivity counts even under a system hint window)."""
    out = vxd.adb("shell", "dumpsys", "activity", "activities")
    m = re.search(r"(?:topResumedActivity|mResumedActivity|ResumedActivity)[:=]\s*ActivityRecord\{\S+ \S+ ([^ }]+)", out)
    return m.group(1) if m else ""


def close_ad():
    hint = vxd.find("Got it", any_pkg=True)  # "Viewing full screen" hint on newer Android
    if hint:
        vxd.tap_node(hint)
        time.sleep(1)
    tap("Close", 2)


def screen_size():
    out = vxd.adb("shell", "wm", "size")
    m = re.search(r"Override size: (\d+)x(\d+)", out) or re.search(r"Physical size: (\d+)x(\d+)", out)
    return int(m.group(1)), int(m.group(2))


def swipe_up(times=1):
    """Scrolls inside the app: from 70 % to 30 % of the height, clear of the system gesture areas."""
    w, h = screen_size()
    for _ in range(times):
        vxd.adb("shell", "input", "swipe", str(w // 2), str(h * 7 // 10), str(w // 2), str(h * 3 // 10), "400")
        time.sleep(0.9)


def swipe_down(times=1):
    """Scrolls back up. Starts low (55 %), inside the list: a pinned header or card above it doesn't scroll."""
    w, h = screen_size()
    for _ in range(times):
        vxd.adb("shell", "input", "swipe", str(w // 2), str(h * 55 // 100), str(w // 2), str(h * 88 // 100), "400")
        time.sleep(0.9)


def scroll_to(query, down=True, tries=8):
    """Scrolls the current list or sheet until query is on screen and clear of the floating nav bar
    and system bars (between 12 % and 80 % of the height); returns its node or None."""
    _, h = screen_size()
    n = None
    for _ in range(tries):
        n = vxd.find(query)
        if n and h * 0.12 < (n["bounds"][1] + n["bounds"][3]) / 2 < h * 0.8:
            return n
        below = n is not None and (n["bounds"][1] + n["bounds"][3]) / 2 >= h * 0.8
        (swipe_up if (down or below) else swipe_down)(1)
    return n


def text_in(query):
    vxd.adb("shell", "input", "text", query.replace(" ", "%s"))
    time.sleep(0.5)
    vxd.hide_keyboard()


def stable_shot(name, tries=6):
    """A screenshot taken once the screen stops moving (two shots in a row almost identical)."""
    from PIL import Image, ImageChops
    prev = None
    path = vxd.shot(name)
    for _ in range(tries):
        im = Image.open(path).convert("RGB")
        if prev is not None:
            diff = ImageChops.difference(im, prev).convert("L").point(lambda v: 255 if v > 16 else 0)
            changed = sum(1 for v in diff.resize((im.width // 8, im.height // 8)).tobytes() if v)
            if changed < diff.width * diff.height // 64 * 0.01:  # under 1 % of the screen moved
                return path
        prev = im
        time.sleep(0.6)
        path = vxd.shot(name)
    return path


def wait_log(pattern, timeout=12.0):
    """Waits for a VAJRAX log line containing pattern (the app logs its ad decisions)."""
    end = time.time() + timeout
    while time.time() < end:
        log = vxd.adb("logcat", "-d", "-v", "brief", check=False)
        hit = next((l for l in log.splitlines() if "VajraX/" in l and pattern in l), None)
        if hit:
            return hit
        time.sleep(1)
    return None


def screen(name):
    """Screenshot + accessibility check + crash check for the current screen."""
    stable_shot(name)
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
        if any(max(abs(a - b) for a, b in zip(im.getpixel((x, y)), bg)) > 3 for x in range(x1, x2, 6)):
            rows.append(y)
    return rows


def banner_band(png_path, top, bottom):
    """The first painted band at least 40 dp tall between top and bottom (px), as (start, end, next),
    where next is where the next painted content starts (or bottom). None if there is no such band."""
    d = vxd.density()
    w, _ = screen_size()
    rows = set(painted_rows(png_path, top, bottom, int(w * 0.06), int(w * 0.94)))
    bands, start = [], None
    for y in range(top, bottom + 1):
        if y in rows and start is None:
            start = y
        if (y not in rows or y == bottom) and start is not None:
            bands.append((start, y))
            start = None
    # An ad creative can have hairline gaps (borders); join bands less than 3 dp apart.
    merged = []
    for b in bands:
        if merged and (b[0] - merged[-1][1]) / d < 3:
            merged[-1] = (merged[-1][0], b[1])
        else:
            merged.append(b)
    bands = merged
    tall = [i for i, b in enumerate(bands) if (b[1] - b[0]) / d >= 40]
    if not tall:
        return None
    i = tall[0]
    nxt = bands[i + 1][0] if i + 1 < len(bands) else bottom
    return bands[i][0], bands[i][1], nxt


def relaunch():
    vxd.adb("shell", "am", "force-stop", vxd.PKG)
    vxd.adb("shell", "am", "start", "-n", f"{vxd.PKG}/.MainActivity")
    time.sleep(7)


def start_routine_from_discover(use_label, expect_log):
    """Discover > Use <template> > (the break ad is prepared on Customize) > Switch.

    Returns (focused window after the switch, the matching ad log line or None)."""
    crashed = vxd.crashes()  # keep the evidence before clearing the log
    if crashed:
        log(False, "no crash before starting a routine from Discover", crashed[0])
    vxd.adb("logcat", "-c")
    tap("Discover", 2)
    tap(use_label, 2)
    line = wait_log(expect_log, 15)
    tap("Switch to this routine", 1.5)
    tap("Switch", 6)
    return focus(), line


def reminder_actions():
    out = vxd.adb("shell", "dumpsys", "notification", "--noredact")
    block = out[out.find("pkg=" + vxd.PKG):]
    block = block[:block.find("NotificationRecord(", 10)] if "NotificationRecord(" in block[10:] else block
    return re.findall(r'\[\d\] "([^"]+)"', block), re.findall(r"android\.title=String \(([^)]*)\)", block)[:1]


def journey(apk):
    vxd.adb("uninstall", vxd.PKG, check=False)
    if not step("install", "Success" in vxd.adb("install", "-r", apk)):
        return
    # Release builds show real ads: scripted and random taps on them are invalid traffic.
    if not step("debug build (test ads only)", "uid=" in vxd.adb("shell", "run-as", vxd.PKG, "id", check=False)):
        vxd.adb("uninstall", vxd.PKG, check=False)
        return
    vxd.adb("logcat", "-c")
    vxd.adb("shell", "am", "start", "-n", f"{vxd.PKG}/.MainActivity")

    # Welcome
    step("welcome shows Get started", wait_for("Get started", 20))
    step("welcome names ads and crash reports", wait_for("Free with ads"))
    # 1.0 is offline-only: no account, sign-in, backup or sync anywhere.
    step("1.0: no sign-in on the welcome screen", not vxd.find("I already have an account"))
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
    # Android 13+: reminders need the notification permission; the app asks right here, in context.
    sdk = int(vxd.adb("shell", "getprop", "ro.build.version.sdk").strip() or 0)
    if sdk >= 33:
        allow = None
        for _ in range(8):
            # Exactly "Allow", in the system permission dialog only.
            allow = next((n for n in vxd.nodes() if "permissioncontroller" in n["pkg"] and vxd.label(n) == "Allow"), None)
            if allow:
                break
            time.sleep(0.7)
        if step("notification permission asked after choosing reminders (Android 13+)", allow):
            vxd.tap_node(allow)
            time.sleep(1.5)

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
    d = vxd.density()
    _, h = screen_size()
    header = vxd.find("Edit routine", ns)
    header_top = header["bounds"][1] if header else int(h * 0.7)
    # Newer Android exposes the ad's AndroidView/WebView in the accessibility tree; older ones don't,
    # so fall back to finding the banner as a painted band in the screenshot.
    slot = next((n for n in ns if "ViewFactoryHolder" in n["cls"] and n["bounds"][3] <= header_top), None)
    if slot:
        band = (slot["bounds"][1], slot["bounds"][3], header_top)
    else:
        band = None
    above_nodes = [n for n in ns if (vxd.label(n) or n["clickable"]) and n["bounds"][3] < h * 0.45
                   and not (slot and n["bounds"][1] >= slot["bounds"][1])]
    # The dashboard card's lowest control (its prompt strip, when there is one) sits above the banner.
    card_bottom = max((n["bounds"][3] for n in above_nodes if not band or n["bounds"][3] <= band[0]), default=0)
    if not band:
        # Skip the card's padding and shadow, then the first painted band of banner height.
        band = banner_band(os.path.join(vxd.OUT, "06-today.png"), card_bottom + int(28 * d), int(h * 0.7))
        if band and ((band[1] - band[0]) / d > 130 or band[1] > header_top):
            band = None
        if band:
            band = (band[0], band[1], min(band[2], header_top))
    if band:
        above = (band[0] - card_bottom) / d
        below = (band[2] - band[1]) / d
        step("banner shown on Today", True, f"{(band[1] - band[0]) / d:.0f} dp tall")
        step("banner keeps >= 24 dp from the button above and the habits below",
             above >= 24 and below >= 24, f"{above:.0f} dp above, {below:.0f} dp below")
    else:
        step("banner shown on Today", False, "no banner band: offline or no fill")
    swipe_up(2)
    ns = vxd.nodes()
    offer = vxd.find("Ad-free day", ns)
    box = vxd.find("Add a habit", ns)
    step("Ad-free day offer sits at the end of the list", offer and box and offer["bounds"][1] > box["bounds"][1],
         "" if offer else "offer not shown: no rewarded ad loaded")
    swipe_down(3)  # back to the top of Today

    # Check-in with undo
    done = scroll_to("Mark done", down=False)
    if done:
        vxd.tap_node(done)
        time.sleep(0.2)
    step("check-in shows Undo", done and (wait_for("Undo", 4) or vxd.find("Done:")))
    screen("07-checked-in")
    time.sleep(4)

    # Add a habit from Today (the header button is at the top of the list)
    add = scroll_to("Add habit", down=False)
    if add:
        vxd.tap_node(add)
        time.sleep(2.5)
    step("Add habit opens the new-habit sheet", wait_for("New habit"))
    tap("e.g. Read 10 pages", 1)
    text_in("Read 10 pages")
    save = scroll_to("Add habit")
    screen("08-new-habit")
    if save:
        vxd.tap_node(save)
        time.sleep(2)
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
    band = switch and first and banner_band(os.path.join(vxd.OUT, "11-report.png"), switch["bounds"][3] + 4, first["bounds"][1] - 30)
    step("Report banner pinned under the header", band, "" if band else "no banner band between the switch and the report")

    # Discover: a routine started there is a break; the full-screen ad shows at most once in 6 hours.
    where, loaded = start_routine_from_discover("Use Deep Work Block", "Break ad loaded")
    step("break ad loads while the user customizes", loaded)
    shown = "AdActivity" in where
    step("break ad after starting a routine from Discover", shown, where)
    if shown:
        screen("12-break-ad")
        close_ad()
    step("Today opens after the ad closes", wait_for("Edit routine", 8))
    # Fresh process, so a new ad would load if allowed: the 6-hour cap must stop it.
    relaunch()
    where, capped = start_routine_from_discover("Use Morning Discipline", "Break ad not loaded")
    step("the 6-hour cap stops the next break ad", capped and "6-hour cap" in capped and "MainActivity" in where,
         f"{capped} / {where}")
    # Positive control: clear only the cap and the ad comes back, so the cap was the reason above.
    vxd.adb("shell", "am", "force-stop", vxd.PKG)
    # One string: adb joins separate arguments with spaces, which would split the sh -c script.
    vxd.adb("shell", f"run-as {vxd.PKG} sh -c \"sed -i '/break_ad_last_shown_ms/d' shared_prefs/vajrax_ads.xml\"",
            check=False)
    prefs = vxd.adb("shell", f"run-as {vxd.PKG} cat shared_prefs/vajrax_ads.xml", check=False)
    step("control setup: 6-hour cap cleared", "break_ad_last_shown_ms" not in prefs)
    relaunch()
    where, loaded = start_routine_from_discover("Use Deep Work Block", "Break ad loaded")
    shown = "AdActivity" in where
    step("with the cap cleared the break ad shows again (control)", loaded and shown, f"{loaded} / {where}")
    if shown:
        close_ad()


    # Profile: no account or sync card in 1.0; the rating row is there
    tap("Profile", 2)
    texts = ""
    for _ in range(8):
        texts += " ".join(vxd.label(n) for n in vxd.nodes())
        if "Open-source licenses" in texts:
            break
        swipe_up()
    step("1.0: no account, backup or sync in Profile",
         not any(w in texts for w in ("Create account", "BACKUP & SYNC", "Backup & sync", "Sign in")))
    step("Profile offers Rate VAJRAX", "Rate VAJRAX" in texts)
    swipe_down(8)

    # Terms: offline wording
    tap("Profile", 2)
    terms = scroll_to("Terms of use", tries=10)
    if terms:
        vxd.tap_node(terms)
        time.sleep(2)
    texts = ""
    for _ in range(14):
        texts += " ".join(vxd.label(n) for n in vxd.nodes())
        if "has no accounts" in texts and "Liability" in texts:
            break
        swipe_up()
    step("Terms say the app has no accounts", "has no accounts" in texts)
    step("Terms don't promise server backup", "password" not in texts.lower() and "backed up on our server" not in texts)
    vxd.adb("shell", "input", "keyevent", "4")
    time.sleep(1)

    # Robo-style stress run
    crashed = vxd.crashes()
    if crashed:
        log(False, "no crash before the monkey run", crashed[0])
    vxd.adb("logcat", "-c")
    wifi_before = vxd.adb("shell", "settings", "get", "global", "wifi_on").strip()
    # Taps and in-app keys only: random swipes can pull down the system shade and change settings.
    # stdout and stderr: monkey reports "// NOT RESPONDING" and "// CRASH" on stderr.
    out = vxd.adb("shell", "monkey", "-p", vxd.PKG, "--pct-touch", "85", "--pct-motion", "0",
                  "--pct-pinchzoom", "0", "--pct-trackball", "0", "--pct-rotation", "0", "--pct-flip", "0",
                  "--pct-nav", "5", "--pct-majornav", "5", "--pct-appswitch", "5", "--pct-syskeys", "0",
                  "--pct-anyevent", "0", "--throttle", "200", "-s", "4242", "-v", "2000", check=False, merge=True)
    if vxd.adb("shell", "settings", "get", "global", "wifi_on").strip() != wifi_before:
        vxd.adb("shell", "svc", "wifi", "enable" if wifi_before == "1" else "disable")
        log(False, "monkey left Wi-Fi as it was", "restored")
    injected = re.search(r"Events injected: (\d+)", out)
    clean = injected and injected.group(1) == "2000" and "NOT RESPONDING" not in out and "// CRASH" not in out
    step("monkey: 2000 random events without a crash or ANR", clean and not vxd.crashes(),
         injected.group(0) if injected else out[-200:])


def main():
    if len(sys.argv) < 2 or not vxd.SERIAL:
        print(__doc__)
        print("VXD_SERIAL is required: this uninstalls VAJRAX (erasing its data) on that one device.")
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
