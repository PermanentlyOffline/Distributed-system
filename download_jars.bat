@echo off
echo === Downloading Required JAR Files ===
echo.

if not exist "lib" mkdir lib
cd lib

echo 1. Downloading RabbitMQ JAR...
powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/rabbitmq/amqp-client/5.16.0/amqp-client-5.16.0.jar' -OutFile 'amqp-client-5.16.0.jar'"

echo 2. Downloading Jackson Databind...
powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.15.2/jackson-databind-2.15.2.jar' -OutFile 'jackson-databind-2.15.2.jar'"

echo 3. Downloading Jackson Core...
powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.15.2/jackson-core-2.15.2.jar' -OutFile 'jackson-core-2.15.2.jar'"

echo 4. Downloading Jackson Annotations...
powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.15.2/jackson-annotations-2.15.2.jar' -OutFile 'jackson-annotations-2.15.2.jar'"

echo 5. Downloading SLF4J API (REQUIRED for RabbitMQ)...
powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.jar' -OutFile 'slf4j-api-1.7.36.jar'"

echo 6. Downloading SLF4J Simple...
powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/1.7.36/slf4j-simple-1.7.36.jar' -OutFile 'slf4j-simple-1.7.36.jar'"

cd ..
echo.
echo === ALL JAR FILES DOWNLOADED SUCCESSFULLY ===
echo Location: lib\ directory
echo Total: 6 JAR files downloaded
pause