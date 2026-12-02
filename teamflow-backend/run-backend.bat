@echo off
echo Starting TeamFlow Backend...
echo Backend will be available at http://localhost:8080
echo Swagger UI: http://localhost:8080/swagger-ui/index.html
echo.
powershell -NoProfile -ExecutionPolicy Bypass -Command "$env:JAVA_HOME='C:\Users\mular\Downloads\oracleJdk-25'; $env:PATH='C:\Users\mular\Downloads\apache-maven-3.9.6\bin;'+$env:PATH; & 'C:\Users\mular\Downloads\apache-maven-3.9.6\bin\mvn.cmd' spring-boot:run -DskipTests"
pause
