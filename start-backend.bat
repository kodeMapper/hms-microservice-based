@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-21"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo Starting Dholakpur Hospital Microservices...

echo Starting Eureka Server (Port 8761)...
start "Eureka Server" cmd /k "cd microservices\eureka-server && mvnw.cmd spring-boot:run"
timeout /t 10

echo Starting Auth Service (Port 8081)...
start "Auth Service" cmd /k "cd microservices\auth-service && mvnw.cmd spring-boot:run"
timeout /t 5

echo Starting Patient Service (Port 8082)...
start "Patient Service" cmd /k "cd microservices\patient-service && mvnw.cmd spring-boot:run"
timeout /t 5

echo Starting Doctor Service (Port 8083)...
start "Doctor Service" cmd /k "cd microservices\doctor-service && mvnw.cmd spring-boot:run"
timeout /t 5

echo Starting Appointment Service (Port 8084)...
start "Appointment Service" cmd /k "cd microservices\appointment-service && mvnw.cmd spring-boot:run"
timeout /t 5

echo Starting API Gateway (Port 8080)...
start "API Gateway" cmd /k "cd microservices\api-gateway && mvnw.cmd spring-boot:run"

echo All services are starting up! Check individual terminal windows for logs.
pause
