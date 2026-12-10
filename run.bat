@echo off
setlocal
echo ===================================================================
echo     🌱 CAMPUS GREEN HABIT TRACKER - WEB TECHNOLOGY PROJECT
echo ===================================================================
echo.
echo Checking Java installation...
java -version
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java runtime not found in PATH.
    pause
    exit /b 1
)

echo.
echo [Step 1/2] Compiling Java source files & Database components...
call compile.bat
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed. Aborting startup.
    pause
    exit /b 1
)

echo.
echo [Step 2/2] Launching Campus Green Habit Tracker with Persistent Database...
echo Web URL: http://localhost:8080/index.html
echo.
echo Opening default web browser...
start http://localhost:8080/index.html

echo Server is active on port 8080. Press Ctrl+C to stop.
echo Database: Embedded H2 SQL Database (Storage: data/campus_green.mv.db)
echo.
java -cp "lib\winstone.jar;lib\h2.jar" winstone.Launcher --webroot=WebContent --httpPort=8080 --commonLibFolder=lib

pause
