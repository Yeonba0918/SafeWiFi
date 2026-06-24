@echo off
setlocal

set "SDK=C:\Users\Heechan\AppData\Local\Android\Sdk"
set "AVD=Medium_Phone_API_36.0"
set "PROJECT=%~dp0"
set "ADB=%SDK%\platform-tools\adb.exe"
set "EMULATOR=%SDK%\emulator\emulator.exe"
set "APK=%PROJECT%app\build\outputs\apk\debug\app-debug.apk"

pushd "%PROJECT%"

if not exist "%APK%" (
    echo SafeWiFi APK not found. Building debug APK...
    call "%PROJECT%gradlew.bat" assembleDebug
    if errorlevel 1 goto fail
)

echo Starting Android VM if needed...
"%ADB%" start-server >nul
"%ADB%" get-state >nul 2>nul
if errorlevel 1 (
    start "SafeWiFi Android VM" "%EMULATOR%" -avd "%AVD%" -netdelay none -netspeed full
)

echo Waiting for Android to boot...
"%ADB%" wait-for-device

:bootloop
set "BOOT="
for /f "delims=" %%b in ('"%ADB%" shell getprop sys.boot_completed 2^>nul') do set "BOOT=%%b"
if not "%BOOT%"=="1" (
    timeout /t 3 /nobreak >nul
    goto bootloop
)

echo Installing SafeWiFi...
"%ADB%" install -r "%APK%"
if errorlevel 1 goto fail

echo Launching SafeWiFi...
"%ADB%" shell monkey -p com.safewifi.app -c android.intent.category.LAUNCHER 1

echo.
echo SafeWiFi is running in the Android VM.
popd
pause
exit /b 0

:fail
echo.
echo Failed to launch SafeWiFi. Check the messages above.
popd
pause
exit /b 1
