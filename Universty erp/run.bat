@echo off
REM University ERP System - Run Script
REM This script compiles and launches the ERP system

setlocal enabledelayedexpansion

REM Set the project directory
set PROJECT_DIR=%~dp0
cd /d "%PROJECT_DIR%"

echo.
echo ========================================
echo University ERP System Launcher (taken help from ai for run file )
echo ========================================
echo.

REM Check if output directory exists, create if not
if not exist "out\classes" (
    echo Creating output directory...
    mkdir out\classes
)

echo Compiling Java sources...
echo.

REM Compile all Java sources
setlocal enabledelayedexpansion
for /r "src\main\java" %%F in (*.java) do (
    set "FILES=!FILES! "%%F""
)

javac -d "out\classes" -cp "lib\*;." !FILES!

REM Check compilation result
if !errorlevel! neq 0 (
    echo.
    echo ERROR: Compilation failed!
    echo Please check the errors above and try again.
    echo.
    pause
    exit /b 1
)

echo.
echo Compilation successful!
echo.
echo Starting University ERP System...
echo.

REM Run the application
java -cp "out\classes;lib\*" edu.univ.erp.Main

REM If app closes, show a message
if !errorlevel! neq 0 (
    echo.
    echo ERROR: Failed to start the application.
    echo Please ensure Java is installed and accessible.
    echo.
    pause
    exit /b 1
)

endlocal
