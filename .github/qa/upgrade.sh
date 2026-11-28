#!/usr/bin/env bash
set -euo pipefail
apk=Readrops-OLED-debug.apk
package=com.readrops.app.debug
adb install -t "$RUNNER_TEMP/previous/$apk"
adb shell am start -W -n "$package/com.readrops.app.MainActivity"
adb shell "run-as $package touch oled-upgrade-check"
adb install -r -t "$RUNNER_TEMP/candidate/$apk"
adb shell "run-as $package ls oled-upgrade-check"
adb shell dumpsys package "$package" > "$RUNNER_TEMP/package-info"
grep 'versionCode=24 ' "$RUNNER_TEMP/package-info"
adb shell am start -W -n "$package/com.readrops.app.MainActivity"
adb shell pidof "$package"
