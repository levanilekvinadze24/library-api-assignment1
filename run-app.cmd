@echo off
rem Starts the application with the built-in H2 database (no database installation needed).
rem If an older copy of the app (Java) is still running on port 8080, it is stopped first.
rem Then open http://localhost:8080/swagger-ui.html and click "Authorize" (user / user123).
rem Press Ctrl+C in this window to stop the application.
cd /d "%~dp0"

for /f "tokens=5" %%P in ('netstat -ano ^| findstr /r /c:":8080 .*LISTENING"') do (
    tasklist /fi "PID eq %%P" | findstr /i "java" >nul
    if not errorlevel 1 (
        echo Stopping the old running copy of the app (process %%P^)...
        taskkill /PID %%P /F >nul
        timeout /t 2 /nobreak >nul
    ) else (
        echo WARNING: port 8080 is used by another program ^(process %%P^), not by this app.
    )
)

echo Starting the application... when you see "Started LibraryApiApplication", open:
echo    http://localhost:8080/swagger-ui.html
echo Log in with the "Authorize" button:  user / user123
echo.
call mvnw.cmd -B spring-boot:run -Dspring-boot.run.profiles=h2
pause
