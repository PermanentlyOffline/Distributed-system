@echo off
echo ========================================
echo  Compiling Distributed Matrix Processor
echo ========================================
echo.

echo [1/2] Creating target directory...
if not exist "target" mkdir target
if not exist "target\classes" mkdir target\classes

echo [2/2] Compiling Java files...
javac -encoding UTF-8 -cp ".;lib\*" src\main\java\finki\distributed\*.java -d target\classes

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo  COMPILATION SUCCESSFUL!
    echo ========================================
    echo.
    echo To run:
    echo   1. Open run_worker.bat (first)
    echo   2. Open run_gui.bat (second)
    echo.
    echo Press any key to continue...
) else (
    echo.
    echo ========================================
    echo  COMPILATION FAILED!
    echo ========================================
    echo.
    echo Common issues:
    echo 1. Missing JAR files - run download_jars.bat
    echo 2. Java not in PATH - check with: java -version
    echo 3. UTF-8 encoding issues - try without -encoding UTF-8
    echo.
    echo Press any key to continue...
)

pause >nul