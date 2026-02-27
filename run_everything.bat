@echo off
echo ========================================
echo  Complete System Startup
echo ========================================
echo.
echo This will start everything for you:
echo 1. Check libraries
echo 2. Compile code
echo 3. Start Worker
echo 4. Start GUI
echo.
pause

echo.
echo Step 1: Checking for required JAR files...
if not exist "lib\slf4j-api-1.7.36.jar" (
    echo Missing libraries. Please run download_jars.bat first.
    echo Then run this script again.
    pause
    exit /b 1
)

echo.
echo Step 2: Compiling project...
call compile.bat
if %errorlevel% neq 0 (
    pause
    exit /b 1
)

echo.
echo Step 3: Checking RabbitMQ...
echo Please ensure RabbitMQ is running.
echo If not, run start_rabbitmq.bat first.
echo.
pause

echo.
echo Step 4: Starting Worker...
start "Matrix Worker" run_worker.bat
timeout /t 3 >nul

echo.
echo Step 5: Starting GUI...
start "Matrix Client GUI" run_gui.bat

echo.
echo ========================================
echo  All components started!
echo ========================================
echo.
echo ✓ Matrix Worker is running
echo ✓ Matrix Client GUI is running
echo.
echo RabbitMQ Management: http://localhost:15672
echo Username: guest | Password: guest
echo.
pause