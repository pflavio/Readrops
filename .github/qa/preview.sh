#!/usr/bin/env bash
set -euo pipefail
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb shell wm size 900x1700
adb shell wm density 350
mkdir -p screenshots
for screen in timeline reader; do
  show_reader=false
  if [[ "$screen" == reader ]]; then show_reader=true; fi
  adb shell am start -S -W -n com.readrops.app.debug/com.readrops.app.OledPreviewActivity --ez reader "$show_reader"
  found=false
  for attempt in {1..12}; do
    adb shell uiautomator dump /sdcard/window.xml >/dev/null
    dump=$(adb shell cat /sdcard/window.xml)
    if [[ "$dump" == *"What the night sky reveals"* ]]; then found=true; break; fi
    sleep 1
  done
  [[ "$found" == true ]]
  sleep 1
  adb exec-out screencap -p > "screenshots/$screen.png"
done
