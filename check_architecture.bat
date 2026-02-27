@echo off
echo ========================================
echo  Check System Architecture
echo ========================================
echo.

echo Method 1: systeminfo
systeminfo | findstr /B /C:"System Type"
echo.

echo Method 2: wmic
wmic os get osarchitecture
echo.

echo Method 3: environment variable
echo PROCESSOR_ARCHITECTURE: %PROCESSOR_ARCHITECTURE%
echo PROCESSOR_IDENTIFIER: %PROCESSOR_IDENTIFIER%
echo.

echo ========================================
echo  RESULT:
echo ========================================
echo.

if "%PROCESSOR_ARCHITECTURE%"=="AMD64" (
    echo ✓ You have AMD64/x64 system
    echo ✓ Download: Docker Desktop for Windows (AMD64)
    echo ✓ Link: https://desktop.docker.com/win/main/amd64/Docker%20Desktop%20Installer.exe
) else if "%PROCESSOR_ARCHITECTURE%"=="ARM64" (
    echo ✓ You have ARM64 system
    echo ✓ Download: Docker Desktop for Windows (ARM64)
    echo ✓ Link: https://desktop.docker.com/win/main/arm64/Docker%20Desktop%20Installer.exe
) else (
    echo ✗ Unknown architecture: %PROCESSOR_ARCHITECTURE%
    echo Please check manually.
)

echo.
pause