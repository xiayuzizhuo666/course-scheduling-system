@echo off
setlocal
set "ROOT_DIR=%~dp0"
set "BACKEND_DIR=%ROOT_DIR%backend\scheduling-api"
set "FRONTEND_DIR=%ROOT_DIR%frontend"
if not exist "%ROOT_DIR%backend\scheduling-api\pom.xml" (
  echo [ERROR] Backend API module not found under "%ROOT_DIR%backend\scheduling-api"
  exit /b 1
)

where java >nul 2>nul || (echo [ERROR] Java 17+ is required. & exit /b 1)
where mvn >nul 2>nul || (echo [ERROR] Maven 3.9+ is required. & exit /b 1)
where node >nul 2>nul || (echo [ERROR] Node.js 18+ is required. & exit /b 1)
where npm >nul 2>nul || (echo [ERROR] npm is required. & exit /b 1)

for /f "tokens=5" %%p in ('netstat -ano ^| findstr /r ":5173 .*LISTENING"') do set FRONT_PID=%%p
if defined FRONT_PID (
  echo [ERROR] Port 5173 is already in use by PID %FRONT_PID%. Please close it and retry.
  exit /b 1
)

for /f "tokens=5" %%p in ('netstat -ano ^| findstr /r ":8080 .*LISTENING"') do set BACK_PID=%%p
if defined BACK_PID (
  echo [ERROR] Port 8080 is already in use by PID %BACK_PID%. Please close it and retry.
  exit /b 1
)

echo [ICS] Starting backend (Spring Boot, profile=local) ...
start "ICS Backend" cmd /k "chcp 65001 >nul && cd /d ""%BACKEND_DIR%"" && mvn -Dspring-boot.run.profiles=local -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8 -Dconsole.encoding=UTF-8" spring-boot:run"

echo [ICS] Starting frontend (Vite, strict port 5173) ...
start "ICS Frontend" cmd /k "chcp 65001 >nul && cd /d ""%FRONTEND_DIR%"" && if not exist node_modules (npm install) && npm run dev -- --host 127.0.0.1 --port 5173 --strictPort"

echo [ICS] Startup triggered.
echo [ICS] Frontend: http://127.0.0.1:5173
echo [ICS] Backend:  http://127.0.0.1:8080/actuator/health
endlocal
