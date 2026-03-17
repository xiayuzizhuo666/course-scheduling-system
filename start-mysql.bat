@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul

set "ROOT_DIR=%~dp0"
set "BACKEND_DIR=%ROOT_DIR%backend\scheduling-api"
set "FRONTEND_DIR=%ROOT_DIR%frontend"
set "MYSQL_PATH=C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"

echo ============================================
echo   智能课程排课系统 - MySQL版本启动
echo ============================================
echo.

where java >nul 2>nul || (echo [ERROR] Java 17+ is required. & pause & exit /b 1)
where mvn >nul 2>nul || (echo [ERROR] Maven 3.9+ is required. & pause & exit /b 1)
where node >nul 2>nul || (echo [ERROR] Node.js 18+ is required. & pause & exit /b 1)
where npm >nul 2>nul || (echo [ERROR] npm is required. & pause & exit /b 1)

echo [1/4] 检查MySQL服务状态...
sc query MySQL84 | find "RUNNING" >nul 2>&1
if errorlevel 1 (
    echo [WARN] MySQL服务未运行，尝试启动...
    net start MySQL84 >nul 2>&1
    if errorlevel 1 (
        echo [ERROR] 无法启动MySQL服务，请手动启动
        pause
        exit /b 1
    )
)
echo [OK] MySQL服务运行正常

echo.
echo [2/4] 配置数据库连接...
set /p MYSQL_USER="请输入MySQL用户名 (默认root): "
if "%MYSQL_USER%"=="" set MYSQL_USER=root

echo 请输入MySQL密码:
set /p MYSQL_PASS=""

echo.
echo [3/4] 检查数据库...
if "%MYSQL_PASS%"=="" (
    "%MYSQL_PATH%" -u %MYSQL_USER% -e "CREATE DATABASE IF NOT EXISTS course_scheduling DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>nul
) else (
    "%MYSQL_PATH%" -u %MYSQL_USER% -p%MYSQL_PASS% -e "CREATE DATABASE IF NOT EXISTS course_scheduling DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>nul
)

if errorlevel 1 (
    echo [ERROR] 无法连接MySQL或创建数据库，请检查用户名密码
    pause
    exit /b 1
)
echo [OK] 数据库准备完成

for /f "tokens=5" %%p in ('netstat -ano ^| findstr /r ":5173 .*LISTENING"') do set FRONT_PID=%%p
for /f "tokens=5" %%p in ('netstat -ano ^| findstr /r ":8080 .*LISTENING"') do set BACK_PID=%%p

echo.
echo [4/4] 启动服务...

echo 启动后端服务 (MySQL模式)...
set MYSQL_CMD=-Dspring-boot.run.profiles=mysql -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8 -Dconsole.encoding=UTF-8"
if not "%MYSQL_PASS%"=="" set MYSQL_CMD=%MYSQL_CMD% -DMYSQL_PASSWORD=%MYSQL_PASS%
if not "%MYSQL_USER%"=="root" set MYSQL_CMD=%MYSQL_CMD% -DMYSQL_USER=%MYSQL_USER%

start "ICS Backend (MySQL)" cmd /k "chcp 65001 >nul && cd /d ""%BACKEND_DIR%"" && mvn spring-boot:run %MYSQL_CMD%"

echo 启动前端服务...
start "ICS Frontend" cmd /k "chcp 65001 >nul && cd /d ""%FRONTEND_DIR%"" && if not exist node_modules (npm install) && npm run dev -- --host 127.0.0.1 --port 5173 --strictPort"

echo.
echo ============================================
echo   启动完成!
echo ============================================
echo.
echo   前端: http://127.0.0.1:5173
echo   后端: http://127.0.0.1:8080/actuator/health
echo   数据库: MySQL course_scheduling
echo.
echo   默认账号: admin / 123456
echo ============================================
endlocal
