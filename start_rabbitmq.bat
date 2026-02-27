@echo off
echo ========================================
echo  Starting RabbitMQ (Local Installation)
echo ========================================
echo.

echo Starting RabbitMQ service...
echo.

REM Пробај да го стартуваш RabbitMQ сервисот
REM Овие команди се за Windows со RabbitMQ инсталирано како сервис

echo Method 1: Using Windows Services...
sc start RabbitMQ >nul 2>&1

if %errorlevel% equ 0 (
    echo ✓ RabbitMQ service started successfully!
) else (
    echo Method 2: Trying rabbitmq-server.bat...
    
    REM Обиди се да ја најдеш RabbitMQ инсталацијата
    where rabbitmq-server.bat >nul 2>&1
    if %errorlevel% equ 0 (
        echo Found rabbitmq-server.bat
        start "" rabbitmq-server.bat
        echo ✓ RabbitMQ started from command line
    ) else (
        echo Method 3: Check if RabbitMQ is already running...
        
        REM Провери дали RabbitMQ веќе работи
        netstat -an | findstr ":5672" >nul
        if %errorlevel% equ 0 (
            echo ✓ RabbitMQ is already running on port 5672
        ) else (
            echo.
            echo ✗ Could not start RabbitMQ automatically.
            echo.
            echo Please start RabbitMQ manually:
            echo 1. Open Windows Services (services.msc)
            echo 2. Find "RabbitMQ" service
            echo 3. Right-click and select "Start"
            echo.
            echo OR run from command line:
            echo C:\Program Files\RabbitMQ Server\rabbitmq_server-3.12.0\sbin\rabbitmq-server.bat
        )
    )
)

echo.
echo ========================================
echo  RabbitMQ Information
echo ========================================
echo.
echo Management Console: http://localhost:15672
echo Username: guest
echo Password: guest
echo Port: 5672 (AMQP)
echo.
echo To verify RabbitMQ is running:
echo 1. Open browser to: http://localhost:15672
echo 2. Or check port: netstat -an | findstr ":5672"
echo.
pause