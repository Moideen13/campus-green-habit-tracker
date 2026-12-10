@echo off
setlocal enabledelayedexpansion
echo ========================================================
echo   Campus Green Habit Tracker - Project Compiler
echo ========================================================
echo.

if not exist "WebContent\WEB-INF\classes" mkdir "WebContent\WEB-INF\classes"
if not exist "WebContent\WEB-INF\lib" mkdir "WebContent\WEB-INF\lib"
if exist "lib\h2.jar" if not exist "WebContent\WEB-INF\lib\h2.jar" copy "lib\h2.jar" "WebContent\WEB-INF\lib\h2.jar" >nul

echo Compiling Java Models, Database, Repository, and Servlets...
javac -cp "lib\servlet-api.jar;lib\h2.jar" -d "WebContent\WEB-INF\classes" "src\com\campusgreen\model\*.java" "src\com\campusgreen\database\*.java" "src\com\campusgreen\repository\*.java" "src\com\campusgreen\servlet\*.java"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [SUCCESS] Compilation completed successfully!
    echo Classes generated in WebContent\WEB-INF\classes
) else (
    echo.
    echo [ERROR] Compilation failed.
)
echo.
