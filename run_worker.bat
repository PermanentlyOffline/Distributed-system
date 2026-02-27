@echo off
echo ========================================
echo  Starting Matrix Worker
echo ========================================
echo.
echo Note: RabbitMQ must be running first!
echo Press Ctrl+C to stop the worker
echo ========================================
echo.

java -cp "target\classes;lib\*" finki.distributed.MatrixWorker