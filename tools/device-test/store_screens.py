#!/usr/bin/env python3
"""Play Store phone screenshots, 1080x1920 (9:16, the size Play needs for screenshot-based
recommendations), from a debug build with demo data.

  VXD_SERIAL=emulator-5554 python3 store_screens.py app-debug.apk demo.db [WxH [density]]

Phone: 1080x1920 (default). 7-inch tablet: 1080x1920 at density 280 (617 dp wide, portrait). 10-inch
tablet: 2560x1440 at density 320 (1280x720 dp, landscape). Tablet screenshots must be 1080-7680 px,
9:16 or 16:9.

Uses an EMULATOR only: it changes the display size, status bar (demo mode) and airplane mode, and
replaces VAJRAX's data with demo.db; all settings are restored at the end. Airplane mode keeps test
ads off the screenshots. Output: $VXD_OUT (default ./store).
"""
import os
import sys
import time

import vxd

PKG = vxd.PKG


def sh(*args):
    return vxd.adb("shell", *args, check=False)


def demo_mode(on):
    if on:
        sh("settings", "put", "global", "sysui_demo_allowed", "1")
        for extra in (["command", "enter"],
                      ["command", "clock", "hhmm", time.strftime("%H%M")],
                      ["command", "battery", "level", "100", "plugged", "false"],
                      ["command", "network", "wifi", "show", "level", "4", "fully", "true", "airplane", "hide", "mobile", "show", "datatype", "none"],
                      ["command", "notifications", "visible", "false"]):
            args = ["am", "broadcast", "-a", "com.android.systemui.demo"]
            for i in range(0, len(extra), 2):
                args += ["-e", extra[i], extra[i + 1]]
            sh(*args)
    else:
        sh("am", "broadcast", "-a", "com.android.systemui.demo", "-e", "command", "exit")
        sh("settings", "put", "global", "sysui_demo_allowed", "0")


def tap(query, wait=2.0):
    n = vxd.find(query)
    if not n:
        print("not found:", query)
        return False
    vxd.tap_node(n)
    time.sleep(wait)
    return True


def main():
    if not vxd.SERIAL.startswith("emulator-"):
        sys.exit("Emulator only (set VXD_SERIAL=emulator-…): this changes display and network settings.")
    apk, db = sys.argv[1], sys.argv[2]
    size = sys.argv[3] if len(sys.argv) > 3 else "1080x1920"
    dpi = sys.argv[4] if len(sys.argv) > 4 else None
    vxd.OUT = os.environ.get("VXD_OUT", "store")
    vxd.adb("uninstall", PKG, check=False)
    vxd.adb("install", "-r", apk)
    sh("pm", "grant", PKG, "android.permission.POST_NOTIFICATIONS")
    sh("am", "start", "-W", "-n", f"{PKG}/.MainActivity")
    time.sleep(4)
    sh("am", "force-stop", PKG)
    vxd.adb("push", db, "/data/local/tmp/vx-demo.db")
    sh("chmod", "644", "/data/local/tmp/vx-demo.db")
    sh(f"run-as {PKG} sh -c \"cp /data/local/tmp/vx-demo.db databases/vajrax.db && rm -f databases/vajrax.db-wal databases/vajrax.db-shm\"")
    try:
        sh("cmd", "connectivity", "airplane-mode", "enable")
        sh("wm", "size", size)
        if dpi:
            sh("wm", "density", dpi)
        demo_mode(True)
        time.sleep(2)
        sh("am", "start", "-W", "-n", f"{PKG}/.MainActivity")
        time.sleep(6)
        shots = []
        w, h = (int(v) for v in size.split("x"))

        def scroll(up_to_down):
            a, b = (h * 55 // 100, h * 88 // 100) if up_to_down else (h * 70 // 100, h * 35 // 100)
            sh("input", "swipe", str(w // 2), str(a), str(w // 2), str(b), "400")
            time.sleep(1)

        def drag(dy):
            """Scrolls the content up by dy px and stops dead (a pause before lifting = no fling)."""
            start = h * 80 // 100 if dy > 0 else h * 30 // 100
            end = max(h * 15 // 100, min(h * 85 // 100, start - dy))
            x = str(w // 2)
            sh("input", "motionevent", "DOWN", x, str(start))
            for i in range(1, 9):
                sh("input", "motionevent", "MOVE", x, str(start + (end - start) * i // 8))
            time.sleep(0.4)
            sh("input", "motionevent", "UP", x, str(end))
            time.sleep(1.2)

        def bring_top_to(query, y):
            """Scrolls until the node's top edge sits at y (two passes absorb the touch slop)."""
            for _ in range(2):
                n = vxd.find(query)
                if not n:
                    print("not found:", query)
                    return
                dy = n["bounds"][1] - y
                if abs(dy) < 12:
                    return
                drag(dy)

        shots.append(vxd.shot("01-today"))
        if tap("Notes", 3.5):  # the NOW habit's sheet with every check-in option
            shots.append(vxd.shot("02-check-in-sheet"))
            sh("input", "keyevent", "4")
            time.sleep(1.5)
        for _ in range(3):
            scroll(True)
        if tap("Show as dial", 3):
            shots.append(vxd.shot("03-today-dial"))
            tap("Show as list", 2)
        tap("Calendar", 3)
        shots.append(vxd.shot("04-calendar"))
        tap("Month", 2)
        tap("Previous month", 2)
        tap("24", 2)  # a day with check-ins: the day card under the month shows real data
        shots.append(vxd.shot("05-calendar-month"))
        tap("Week", 1)
        tap("Report", 3)
        shots.append(vxd.shot("06-report"))
        tabs = vxd.find("This month")
        # The "This week" chart card right under the pinned header, no half-cut card above it.
        bring_top_to("Done vs planned, by day", (tabs["bounds"][3] if tabs else h // 6) + int(64 * vxd.density()))
        shots.append(vxd.shot("07-report-more"))
        tap("Discover", 3)
        shots.append(vxd.shot("08-discover"))
        tap("Themed plans", 2)
        shots.append(vxd.shot("09-themed-plans"))
        print("\n".join(shots))
    finally:
        demo_mode(False)
        sh("wm", "size", "reset")
        sh("wm", "density", "reset")
        sh("cmd", "connectivity", "airplane-mode", "disable")


if __name__ == "__main__":
    main()
