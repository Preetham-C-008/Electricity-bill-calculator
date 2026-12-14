@echo off
title Electricity Bill Calculator
cd /d "%~dp0"

rem Use the portable Java in the "jre" folder if it exists, otherwise Java installed on the computer.
set "JAVA_CMD=java"
if exist "jre\bin\java.exe" set "JAVA_CMD=jre\bin\java.exe"

"%JAVA_CMD%" -version >nul 2>&1
if errorlevel 1 (
    echo.
    echo Java 17 or newer was not found.
    echo Install Java 17 or put a portable Java 17 JRE in a folder named "jre" next to this file.
    echo See docs\WINDOWS_AND_PENDRIVE.md for the steps.
    echo.
    pause
    exit /b 1
)

if not exist "electricity-bill-calculator.jar" (
    echo.
    echo electricity-bill-calculator.jar was not found in this folder.
    echo.
    pause
    exit /b 1
)

echo.
echo Starting Electricity Bill Calculator...
echo Your browser will open in a few seconds at http://localhost:8080
echo Keep this window open while you use the application. Close it to stop the server.
echo.

start "" /min cmd /c "ping -n 9 127.0.0.1 >nul & start http://localhost:8080"
"%JAVA_CMD%" -jar electricity-bill-calculator.jar %*
pause
