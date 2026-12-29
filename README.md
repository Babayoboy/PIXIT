# Pixit (Flutter shell)

This project runs the Pixit app (`assets/www/pixit.html`) inside a Flutter `WebView`,
so you can build and run it from Android Studio right away. The UI is still the HTML app;
screens are not yet native Flutter widgets.

## Setup
1. Install Flutter and Android Studio (with the Flutter and Dart plugins).
2. In this folder run `./setup.sh` (macOS/Linux) or `setup.bat` (Windows).
   This creates the `android/` folder, adds the INTERNET permission (needed for the Google font),
   and runs `flutter pub get`.
3. Open the folder in Android Studio, choose a device or emulator, and press Run.

## Updating the app
Replace `assets/www/pixit.html` with a newer version and run again.

## Notes
- Data is stored with the page's `localStorage`, which stays on the device.
- Fonts load from Google Fonts, so they need internet; offline falls back to the system font.
- The Android back button leaves the app, since the app handles its own back buttons.
