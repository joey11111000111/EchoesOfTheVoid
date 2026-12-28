@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME set "JAVA_HOME=%LOCALAPPDATA%\Packages\Microsoft.4297127D64EC6_8wekyb3d8bbwe\LocalCache\Local\runtime\java-runtime-epsilon\windows-x64\java-runtime-epsilon"
if not exist "%JAVA_HOME%\bin\javac.exe" set "JAVA_HOME="
echo.
echo    E C H O E S   O F   T H E   V O I D
echo.
echo    1    Inverted Peaks IV
echo    2    Inverted Peaks III
echo    3    Inverted Peaks II
echo    4    Inverted Peaks I
echo    5    Eternal Current
echo    6    Wind Spire - Updraft + A / B / C
echo    7    Void Currents
echo    8    Whispering Gardens
echo    9    Elso sarkanygyozelem   * mindig uj *
echo    W    A melyseg ozvegye   * mindig uj *
echo    R    Gyozelem utan - Eghorgony es 64 gravititszilank   * mindig uj *
echo    S    Stronghold - Echo Lens es receptkonyv   * mindig uj *
echo    B    Stronghold belulrol - teljes felszereles   * mindig uj *
echo    0    Kilepes
echo.
choice /C 1234567890WRSB /N /M "Melyik vilagba indulsz? "
if errorlevel 14 (call :inside & goto done)
if errorlevel 13 (call :stronghold & goto done)
if errorlevel 12 (call :widow -Preward & goto done)
if errorlevel 11 (call :widow & goto done)
if errorlevel 10 exit /b 0
if errorlevel 9 (call :dragon & goto done)
if errorlevel 8 (call :launch gardens WhisperingGardens Gardens & goto done)
if errorlevel 7 (call :launch currents VoidCurrents Currents & goto done)
if errorlevel 6 (call :launch spires WindSpireGallery Spires & goto done)
if errorlevel 5 (call :launch eternal EternalCurrent Eternal & goto done)
if errorlevel 4 (call :launch peaks InvertedPeaks Peaks & goto done)
if errorlevel 3 (call :launch shore InvertedPeaksII Shore & goto done)
if errorlevel 2 (call :launch range InvertedPeaksIII Range & goto done)
if errorlevel 1 (call :launch yard InvertedPeaksIV Yard & goto done)
:done
if not errorlevel 1 exit /b 0
echo A proba nem indult el. A korabbi mentest nem irja felul az elokeszites.
pause
exit /b 1

:inside
if not exist "run-inside\template\level.dat" (
    call gradlew.bat -PclientTests -Pinside prepareInside
    if errorlevel 1 exit /b 1
)
call gradlew.bat --offline -PgardenPreview -Pinside runClient
exit /b %errorlevel%

:stronghold
if not exist "run-stronghold\template\level.dat" (
    call gradlew.bat -PclientTests -Pstronghold prepareStronghold
    if errorlevel 1 exit /b 1
)
call gradlew.bat --offline -PgardenPreview -Pstronghold runClient
exit /b %errorlevel%

:widow
if not exist "run-widow\template-cage\level.dat" (
    call gradlew.bat -PclientTests -Pwidow prepareWidow
    if errorlevel 1 exit /b 1
)
call gradlew.bat --offline -PgardenPreview -Pwidow %1 runClient
exit /b %errorlevel%

:dragon
if not exist "run-dragon\template\level.dat" (
    call gradlew.bat -PclientTests -Pdragon prepareDragon
    if errorlevel 1 exit /b 1
)
call gradlew.bat --offline -PgardenPreview -Pdragon runClient
exit /b %errorlevel%

:launch
if not exist "run-%1\saves\%2\level.dat" (
    call gradlew.bat -PclientTests -P%1 prepare%3
    if errorlevel 1 exit /b 1
    if not exist "run-%1\saves\%2\level.dat" exit /b 1
)
call gradlew.bat --offline -PgardenPreview -P%1 runClient
exit /b %errorlevel%
