@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo.
echo ╔══════════════════════════════════════════════════════════════╗
echo ║          智慧课程排课系统 - MySQL数据库初始化工具            ║
echo ╠══════════════════════════════════════════════════════════════╣
echo ║  版本: v2.0                                                  ║
echo ║  日期: 2025-03-16                                            ║
echo ╚══════════════════════════════════════════════════════════════╝
echo.

:: 设置颜色
for /f %%i in ('echo prompt $E^| cmd') do set "ESC=%%i"
set "GREEN=%ESC%[92m"
set "RED=%ESC%[91m"
set "YELLOW=%ESC%[93m"
set "CYAN=%ESC%[96m"
set "RESET=%ESC%[0m"

:: 检查MySQL服务
echo %CYAN%[1/5] 检查MySQL服务状态...%RESET%
sc query MySQL84 >nul 2>&1
if %errorlevel% equ 0 (
    echo %GREEN%    √ MySQL服务已安装%RESET%
    net start MySQL84 >nul 2>&1
    echo %GREEN%    √ MySQL服务已启动%RESET%
) else (
    sc query MySQL80 >nul 2>&1
    if %errorlevel% equ 0 (
        echo %GREEN%    √ MySQL服务已安装%RESET%
        net start MySQL80 >nul 2>&1
        echo %GREEN%    √ MySQL服务已启动%RESET%
    ) else (
        echo %RED%    × 未检测到MySQL服务%RESET%
        echo.
        echo %YELLOW%请先安装MySQL 8.0或更高版本%RESET%
        echo 下载地址: https://dev.mysql.com/downloads/mysql/
        echo.
        pause
        exit /b 1
    )
)

:: 设置MySQL连接参数
set MYSQL_HOST=localhost
set MYSQL_PORT=3306
set MYSQL_ROOT_PASSWORD=123456
set DB_NAME=scheduling_db

echo.
echo %CYAN%[2/5] 测试MySQL连接...%RESET%
mysql -u root -p%MYSQL_ROOT_PASSWORD% -e "SELECT 1;" >nul 2>&1
if %errorlevel% neq 0 (
    echo %RED%    × MySQL连接失败%RESET%
    echo.
    set /p MYSQL_ROOT_PASSWORD="请输入MySQL root密码: "
    mysql -u root -p%MYSQL_ROOT_PASSWORD% -e "SELECT 1;" >nul 2>&1
    if %errorlevel% neq 0 (
        echo %RED%    × 密码错误，请检查MySQL配置%RESET%
        pause
        exit /b 1
    )
)
echo %GREEN%    √ MySQL连接成功%RESET%

echo.
echo %CYAN%[3/5] 创建数据库...%RESET%
mysql -u root -p%MYSQL_ROOT_PASSWORD% -e "CREATE DATABASE IF NOT EXISTS %DB_NAME% CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>nul
if %errorlevel% equ 0 (
    echo %GREEN%    √ 数据库 '%DB_NAME%' 创建成功%RESET%
) else (
    echo %RED%    × 数据库创建失败%RESET%
    pause
    exit /b 1
)

echo.
echo %CYAN%[4/5] 创建应用用户...%RESET%
mysql -u root -p%MYSQL_ROOT_PASSWORD% -e "CREATE USER IF NOT EXISTS 'scheduling'@'%%' IDENTIFIED BY 'scheduling123';" 2>nul
mysql -u root -p%MYSQL_ROOT_PASSWORD% -e "GRANT ALL PRIVILEGES ON %DB_NAME%.* TO 'scheduling'@'%%';" 2>nul
mysql -u root -p%MYSQL_ROOT_PASSWORD% -e "FLUSH PRIVILEGES;" 2>nul
echo %GREEN%    √ 用户 'scheduling' 创建成功%RESET%

echo.
echo %CYAN%[5/5] 数据库初始化完成%RESET%
echo.
echo ════════════════════════════════════════════════════════════════
echo  数据库连接信息:
echo  ─────────────────────────────────────────────────────────────
echo  主机: %MYSQL_HOST%:%MYSQL_PORT%
echo  数据库: %DB_NAME%
echo  用户名: scheduling
echo  密码: scheduling123
echo  (或使用 root / %MYSQL_ROOT_PASSWORD%)
echo ════════════════════════════════════════════════════════════════
echo.
echo %GREEN%√ MySQL数据库初始化完成！%RESET%
echo.
echo 下一步: 运行 start-mysql.bat 启动系统
echo.
pause
