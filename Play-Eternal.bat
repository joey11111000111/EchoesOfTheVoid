@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME set "JAVA_HOME=%LOCALAPPDATA%\Packages\Microsoft.4297127D64EC6_8wekyb3d8bbwe\LocalCache\Local\runtime\java-runtime-epsilon\windows-x64\java-runtime-epsilon"
if not exist "%JAVA_HOME%\bin\javac.exe" set "JAVA_HOME="
if exist "run-eternal\saves\EternalCurrent\level.dat" goto play
echo Preparing a separate Eternal Current world...
call gradlew.bat -PclientTests -Peternal prepareEternal
if errorlevel 1 goto failed
if not exist "run-eternal\saves\EternalCurrent\level.dat" goto failed
:play
call gradlew.bat --offline -PgardenPreview -Peternal runClient
if not errorlevel 1 exit /b 0
:failed
echo The preview could not start. No changes were made to your Minecraft profiles.
pause
exit /b 1
