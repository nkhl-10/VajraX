#!/usr/bin/env python3
"""Play Store phone screenshots, 1080x2160 (Play allows at most 2:1), from a debug build with demo data.

  VXD_SERIAL=emulator-5554 python3 store_screens.py app-debug.apk demo.db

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
                      ["command", "network", "wifi", "show", "level", "4", "airplane", "hide", "mobile", "hide"],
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
        sh("wm", "size", "1080x2160")
        demo_mode(True)
        time.sleep(2)
        sh("am", "start", "-W", "-n", f"{PKG}/.MainActivity")
        time.sleep(6)
        shots = []
        w, h = 1080, 2160

        def scroll(up_to_down):
            a, b = (h * 55 // 100, h * 88 // 100) if up_to_down else (h * 70 // 100, h * 35 // 100)
            sh("input", "swipe", str(w // 2), str(a), str(w // 2), str(b), "400")
            time.sleep(1)

        shots.append(vxd.shot("01-today"))
        if tap("Notes", 2.5):  # the NOW habit's sheet with every check-in option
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
        shots.append(vxd.shot("05-calendar-month"))
        tap("Week", 1)
        tap("Report", 3)
        shots.append(vxd.shot("06-report"))
        scroll(False)
        shots.append(vxd.shot("07-report-more"))
        tap("Discover", 3)
        shots.append(vxd.shot("08-discover"))
        tap("Themed plans", 2)
        shots.append(vxd.shot("09-themed-plans"))
        print("\n".join(shots))
    finally:
        demo_mode(False)
        sh("wm", "size", "reset")
        sh("cmd", "connectivity", "airplane-mode", "disable")


if __name__ == "__main__":
    main()
