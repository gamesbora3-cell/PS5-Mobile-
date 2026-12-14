@echo off
setlocal
cd /d "%~dp0"
where python >nul 2>&1 || (echo Python 3 gerekli.& pause & exit /b 1)
where gradle >nul 2>&1 || (echo Gradle 8.9 ve JDK 17 gerekli. Alternatif: GitHub Actions.& pause & exit /b 1)
python tools\prepare.py || goto fail
call gradle --no-daemon assembleDebug || goto fail
copy /Y app\build\outputs\apk\debug\app-debug.apk BoraGames-PS5-Launcher.apk || goto fail
echo APK: %CD%\BoraGames-PS5-Launcher.apk
pause
exit /b 0
:fail
echo BUILD FAILED. Ilk hata mesajina bakiniz.
pause
exit /b 1
