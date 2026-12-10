@echo off
setlocal
echo ========================================================
echo   Packaging Campus Green Habit Tracker as Tomcat WAR
echo ========================================================
echo.

call compile.bat
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed. Aborting WAR creation.
    exit /b 1
)

echo Packaging WebContent directory into campus-green-tracker.war...
if exist campus-green-tracker.war del campus-green-tracker.war

powershell -NoProfile -Command "Compress-Archive -Path 'WebContent\*' -DestinationPath 'campus-green-tracker.zip' -Force; Rename-Item -Path 'campus-green-tracker.zip' -NewName 'campus-green-tracker.war' -Force"

if exist campus-green-tracker.war (
    echo.
    echo [SUCCESS] campus-green-tracker.war created successfully!
    echo Location: %CD%\campus-green-tracker.war
    echo Deploy this WAR file directly to Apache Tomcat's webapps directory.
) else (
    echo [ERROR] Failed to generate WAR file.
)
echo.
