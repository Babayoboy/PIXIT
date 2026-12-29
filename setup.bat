@echo off
REM Generates the android/ folder, adds the INTERNET permission, and fetches packages.
call flutter create --platforms=android --org com.pixit --project-name pixit .
powershell -Command "$m='android\app\src\main\AndroidManifest.xml'; $t=Get-Content $m -Raw; if($t -notmatch 'android.permission.INTERNET'){ $t=$t -replace '(<manifest[^>]*>)','$1`r`n    <uses-permission android:name=\"android.permission.INTERNET\"/>'; Set-Content $m $t }"
call flutter pub get
echo Done. Open this folder in Android Studio and press Run.
