#!/usr/bin/env bash
set -euo pipefail
package=com.readrops.app.debug
previous=("$RUNNER_TEMP"/previous/*.apk)
[[ ${#previous[@]} == 1 && -f "${previous[0]}" ]]
adb install -t "${previous[0]}"
adb shell "run-as $package touch oled-upgrade-check"
adb install -r -t "$RUNNER_TEMP/$APK"
adb shell "run-as $package ls oled-upgrade-check"
adb shell dumpsys package "$package" > "$RUNNER_TEMP/installed-package"
grep -F "versionCode=$CODE " "$RUNNER_TEMP/installed-package"
adb shell am start -W -n "$package/com.readrops.app.MainActivity"
adb shell pidof "$package"
