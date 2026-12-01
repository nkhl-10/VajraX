#!/usr/bin/env python3
"""Black-box device driver for VAJRAX (adb + uiautomator), in the spirit of Play's Robo test.

Reads the screen through the accessibility tree (the same tree TalkBack uses), taps by visible text
or content description, takes screenshots and checks for crashes and ANRs. No app code is needed.

  python3 vxd.py texts                 list what is on screen (text / description / bounds / flags)
  python3 vxd.py tap "Get started"     tap the first node whose text or description matches (exact, then substring)
  python3 vxd.py shot NAME             save a screenshot to $VXD_OUT/NAME.png
  python3 vxd.py a11y                  accessibility check of the current screen (labels, 48 dp targets)
  python3 vxd.py crashes               app crashes / ANRs in the log since the last `clear`
Env: VXD_SERIAL (adb serial), VXD_OUT (screenshot dir, default ./out).
"""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = "com.vajrax.android"
SERIAL = os.environ.get("VXD_SERIAL", "")
OUT = os.environ.get("VXD_OUT", "out")


def adb(*args, binary=False, check=True, merge=False):
    """Runs adb on SERIAL. merge=True returns stdout and stderr together (monkey reports ANRs on stderr)."""
    cmd = ["adb"] + (["-s", SERIAL] if SERIAL else []) + list(args)
    r = subprocess.run(cmd, capture_output=True, check=check)
    if binary:
        return r.stdout
    out = r.stdout.decode(errors="replace")
    return out + r.stderr.decode(errors="replace") if merge else out


def density():
    out = adb("shell", "wm", "density")
    m = re.search(r"Override density: (\d+)", out) or re.search(r"Physical density: (\d+)", out)
    return int(m.group(1)) / 160.0


def nodes():
    for _ in range(3):
        adb("shell", "uiautomator", "dump", "/sdcard/vxd.xml", check=False)
        raw = adb("exec-out", "cat", "/sdcard/vxd.xml", binary=True)
        try:
            root = ET.fromstring(raw)
            break
        except ET.ParseError:
            time.sleep(0.8)
    else:
        raise SystemExit("uiautomator dump failed")
    found = []
    for n in root.iter("node"):
        b = re.findall(r"\d+", n.get("bounds", ""))
        if len(b) != 4:
            continue
        x1, y1, x2, y2 = map(int, b)
        found.append({
            "text": n.get("text", ""), "desc": n.get("content-desc", ""), "pkg": n.get("package", ""),
            "cls": n.get("class", ""), "clickable": n.get("clickable") == "true",
            "checkable": n.get("checkable") == "true", "enabled": n.get("enabled") == "true",
            "bounds": (x1, y1, x2, y2),
        })
    return found


def label(n):
    return n["text"] or n["desc"]


def find(query, nodes_=None, any_pkg=False):
    """First node whose text or description matches (exact, then substring). Only VAJRAX's own
    nodes unless any_pkg: a tap meant for the app must never land in the launcher or Settings."""
    ns = [n for n in (nodes_ or nodes()) if any_pkg or n["pkg"] == PKG]
    q = query.lower()
    for exact in (True, False):
        for n in ns:
            for v in (n["text"], n["desc"]):
                if v and ((v.lower() == q) if exact else (q in v.lower())):
                    return n
    return None


def focused_package():
    out = adb("shell", "dumpsys", "window")
    m = re.search(r"mCurrentFocus=Window\{\S+ \S+ ([^/}\s]+)", out)
    return m.group(1) if m else ""


def keyboard_shown():
    return "mInputShown=true" in adb("shell", "dumpsys", "input_method", check=False)


def hide_keyboard():
    """Some keyboards (Gboard on newer Android) ignore ESC; Back closes an open keyboard only."""
    for key in ("111", "4"):
        if not keyboard_shown():
            return
        adb("shell", "input", "keyevent", key)
        time.sleep(1.0)  # let ESC take effect, or Back could close the screen instead of the keyboard


def tap_node(n):
    # An open keyboard can cover the target: the tap would type instead.
    hide_keyboard()
    if n["pkg"] == PKG and focused_package() != PKG:
        raise SystemExit(f"VAJRAX is not in front ({focused_package()!r}); not tapping {label(n)!r}")
    x1, y1, x2, y2 = n["bounds"]
    adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))


def tap(query, wait=1.2):
    n = find(query)
    if not n:
        raise SystemExit(f"NOT FOUND: {query}")
    tap_node(n)
    time.sleep(wait)
    return n


def shot(name):
    os.makedirs(OUT, exist_ok=True)
    for _ in range(3):
        png = adb("exec-out", "screencap", "-p", binary=True)
        if png.startswith(b"\x89PNG") and png.rstrip().endswith(b"IEND\xaeB`\x82"):
            path = os.path.join(OUT, name + ".png")
            open(path, "wb").write(png)
            return path
        time.sleep(1)
    raise SystemExit("screenshot truncated 3 times")


def a11y(ns=None):
    """Play pre-launch style checks: clickable without a label, touch target under 48 dp."""
    d = density()
    ns = ns or nodes()
    app = [n for n in ns if n["pkg"] == PKG]
    # Nodes cut off at the bottom of the window (scrolled partly out of view) are not judged.
    bottom = max((n["bounds"][3] for n in app), default=0)
    issues = []
    for n in app:
        if not (n["clickable"] or n["checkable"]):
            continue
        x1, y1, x2, y2 = n["bounds"]
        if x2 <= x1 or y2 <= y1 or y2 >= bottom - 2:
            continue
        w, h = (x2 - x1) / d, (y2 - y1) / d
        name = label(n)
        if not name:
            # Compose merges a button's text into the clickable node; check children for a label.
            kids = [m for m in ns if m is not n and m["bounds"][0] >= x1 and m["bounds"][2] <= x2
                    and m["bounds"][1] >= y1 and m["bounds"][3] <= y2 and label(m)]
            if not kids:
                issues.append(f"NO LABEL      {n['cls']} at {n['bounds']}")
            name = label(kids[0]) if kids else "?"
        if w < 47.5 or h < 47.5:
            issues.append(f"SMALL TARGET  {w:.0f}x{h:.0f} dp  '{name}' at {n['bounds']}")
    return issues


def crashes():
    """VAJRAX crashes and ANRs since the last `logcat -c` (ANRs are in the system buffer)."""
    lines = adb("logcat", "-d", "-b", "crash", "-b", "main", "-b", "system", "-v", "brief", check=False).splitlines()
    hits = []
    for i, line in enumerate(lines):
        if "ANR in " + PKG in line:
            hits.append(line)
        elif "FATAL EXCEPTION" in line and any("Process: " + PKG in l for l in lines[i + 1:i + 4]):
            hits.append(line + " | " + next(l for l in lines[i + 1:i + 4] if "Process: " + PKG in l))
    return hits


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        return
    cmd, args = sys.argv[1], sys.argv[2:]
    if cmd == "texts":
        for n in nodes():
            if label(n) and n["pkg"] == PKG:
                flags = ("C" if n["clickable"] else "-") + ("K" if n["checkable"] else "-") + ("" if n["enabled"] else " disabled")
                print(f"{flags} {label(n)!r:60.60} {n['bounds']}")
    elif cmd == "tap":
        n = tap(args[0], float(args[1]) if len(args) > 1 else 1.2)
        print("tapped", label(n), n["bounds"])
    elif cmd == "shot":
        print(shot(args[0]))
    elif cmd == "a11y":
        for i in a11y():
            print(i)
    elif cmd == "crashes":
        for l in crashes():
            print(l)
    else:
        print(__doc__)


if __name__ == "__main__":
    main()
