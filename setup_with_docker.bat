@echo off
echo ========================================
echo  Setup After Docker Installation
echo ========================================
echo.

echo Step 1: Stop local RabbitMQ...
net stop RabbitMQ 2>nul

echo Step 2: Start RabbitMQ with Docker...
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management

echo Step 3: Wait for RabbitMQ to start...
echo Waiting 20 seconds (first time may take longer)...
timeout /t 20

echo Step 4: Test connection...
cd /d "C:\Users\Nikola\Desktop\DistributedMatrixProcessor"
java -cp ".;lib\*" SimpleTest

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo  SUCCESS! System is ready.
    echo ========================================
    echo.
    echo Now you can:
    echo 1. Run worker:      run_worker.bat
    echo 2. Run GUI client:  run_gui.bat
    echo.
    echo RabbitMQ Management: http://localhost:15672
    echo Username: guest | Password: guest
) else (
    echo.
    echo Connection still failing. Checking Docker...
    docker ps
    if %errorlevel% neq 0 (
        echo Docker container not running. Try:
        echo docker logs rabbitmq
    )
)

echo.
pause