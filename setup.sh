#!/usr/bin/env bash
# Generates the android/ folder, adds the INTERNET permission, and fetches packages.
set -e
flutter create --platforms=android --org com.pixit --project-name pixit .
M=android/app/src/main/AndroidManifest.xml
if ! grep -q "android.permission.INTERNET" "$M"; then
  sed -i 's#<manifest xmlns:android="http://schemas.android.com/apk/res/android">#&\n    <uses-permission android:name="android.permission.INTERNET"/>#' "$M"
fi
flutter pub get
echo "Done. Open this folder in Android Studio and press Run."
