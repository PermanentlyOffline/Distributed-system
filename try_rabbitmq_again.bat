@echo off
echo ========================================
echo  Final RabbitMQ Fix Attempt
echo ========================================
echo.

echo [1/4] Complete cleanup...
net stop RabbitMQ 2>nul
taskkill /F /IM erl.exe 2>nul
taskkill /F /IM beam.smp 2>nul
rmdir /S /Q "%APPDATA%\RabbitMQ" 2>nul
timeout /t 3

echo [2/4] Find RabbitMQ installation...
set RABBIT_DIR=
for /d %%i in ("C:\Program Files\RabbitMQ Server\rabbitmq_server-*") do set RABBIT_DIR=%%i
if "%RABBIT_DIR%"=="" (
    echo ERROR: RabbitMQ not found!
    echo Please install RabbitMQ or use Docker.
    pause
    exit /b 1
)

echo Found: %RABBIT_DIR%

echo [3/4] Start RabbitMQ MANUALLY (showing logs)...
echo.
echo Please open a NEW Command Prompt AS ADMINISTRATOR and run:
echo.
echo   cd "%RABBIT_DIR%\sbin"
echo   rabbitmq-server.bat
echo.
echo Then watch for errors. Look for "Server startup complete" message.
echo.
pause

echo [4/4] After RabbitMQ starts, test with this:
echo.
echo   cd C:\Users\Nikola\Desktop\DistributedMatrixProcessor
echo   java -cp ".;lib\*" SimpleTest
echo.
pause