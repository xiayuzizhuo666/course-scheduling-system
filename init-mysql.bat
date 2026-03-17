@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul

set "MYSQL_PATH=C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"
set "SQL_FILE=%~dp0sql\init-mysql.sql"
set "DB_NAME=course_scheduling"

echo ============================================
echo   MySQL数据库初始化脚本
echo   智能课程排课系统
echo ============================================
echo.

if not exist "%MYSQL_PATH%" (
    echo [ERROR] MySQL not found at: %MYSQL_PATH%
    echo [INFO] Please update MYSQL_PATH in this script.
    pause
    exit /b 1
)

if not exist "%SQL_FILE%" (
    echo [ERROR] SQL file not found: %SQL_FILE%
    pause
    exit /b 1
)

echo [INFO] MySQL Path: %MYSQL_PATH%
echo [INFO] SQL File: %SQL_FILE%
echo.

set /p MYSQL_USER="请输入MySQL用户名 (默认root): "
if "%MYSQL_USER%"=="" set MYSQL_USER=root

echo.
echo 请输入MySQL密码 (输入时不显示):
set /p MYSQL_PASS=""

echo.
echo ============================================
echo   开始初始化数据库...
echo ============================================
echo.

echo [1/3] 测试MySQL连接...
if "%MYSQL_PASS%"=="" (
    "%MYSQL_PATH%" -u %MYSQL_USER% -e "SELECT VERSION();" >nul 2>&1
) else (
    "%MYSQL_PATH%" -u %MYSQL_USER% -p%MYSQL_PASS% -e "SELECT VERSION();" >nul 2>&1
)

if errorlevel 1 (
    echo [ERROR] MySQL连接失败，请检查用户名和密码
    pause
    exit /b 1
)
echo [OK] MySQL连接成功

echo.
echo [2/3] 执行初始化SQL脚本...
if "%MYSQL_PASS%"=="" (
    "%MYSQL_PATH%" -u %MYSQL_USER% < "%SQL_FILE%" 2>&1
) else (
    "%MYSQL_PATH%" -u %MYSQL_USER% -p%MYSQL_PASS% < "%SQL_FILE%" 2>&1
)

if errorlevel 1 (
    echo [ERROR] SQL执行失败
    pause
    exit /b 1
)
echo [OK] SQL脚本执行成功

echo.
echo [3/3] 验证数据库结构...
if "%MYSQL_PASS%"=="" (
    "%MYSQL_PATH%" -u %MYSQL_USER% -e "USE %DB_NAME%; SHOW TABLES;"
) else (
    "%MYSQL_PATH%" -u %MYSQL_USER% -p%MYSQL_PASS% -e "USE %DB_NAME%; SHOW TABLES;"
)

echo.
echo ============================================
echo   初始化完成!
echo ============================================
echo.
echo   数据库名称: %DB_NAME%
echo   数据表数量: 12张
echo.
echo   下一步: 运行 start-mysql.bat 启动系统
echo ============================================
pause
