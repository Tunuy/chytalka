#!/usr/bin/env bash
# Copies the native home-screen widget into the generated android/ project.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
app=android/app/src/main
pkg=$app/java/com/tunuy/chytalka
mkdir -p "$pkg" "$app/res/layout" "$app/res/xml" "$app/res/drawable"
cp "$here"/java/*.java "$pkg"/
cp "$here"/res/layout/* "$app/res/layout/"
cp "$here"/res/xml/* "$app/res/xml/"
cp "$here"/res/drawable/* "$app/res/drawable/"
m=$app/AndroidManifest.xml
grep -q ChytalkaWidget "$m" || sed -i 's#</application>#    <receiver android:name=".ChytalkaWidget" android:exported="false" android:label="Стрік читання">\n            <intent-filter><action android:name="android.appwidget.action.APPWIDGET_UPDATE" /></intent-filter>\n            <meta-data android:name="android.appwidget.provider" android:resource="@xml/widget_streak_info" />\n        </receiver>\n    </application>#' "$m"
grep -n ChytalkaWidget "$m"
