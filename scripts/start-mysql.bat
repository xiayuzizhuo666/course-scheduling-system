@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo.
echo ╔══════════════════════════════════════════════════════════════╗
echo ║          智慧课程排课系统 - 一键启动工具                     ║
echo ╠══════════════════════════════════════════════════════════════╣
echo ║  版本: v2.0  |  数据库: MySQL                                ║
echo ╚══════════════════════════════════════════════════════════════╝
echo.

:: 设置颜色
for /f %%i in ('echo prompt $E^| cmd') do set "ESC=%%i"
set "GREEN=%ESC%[92m"
set "RED=%ESC%[91m"
set "YELLOW=%ESC%[93m"
set "CYAN=%ESC%[96m"
set "RESET=%ESC%[0m"

:: 获取脚本所在目录
set SCRIPT_DIR=%~dp0
set PROJECT_DIR=%SCRIPT_DIR%..

:: 检查MySQL服务
echo %CYAN%[1/4] 检查MySQL服务...%RESET%
sc query MySQL84 >nul 2>&1
if %errorlevel% equ 0 (
    net start MySQL84 >nul 2>&1
    echo %GREEN%    √ MySQL84 服务已启动%RESET%
) else (
    sc query MySQL80 >nul 2>&1
    if %errorlevel% equ 0 (
        net start MySQL80 >nul 2>&1
        echo %GREEN%    √ MySQL80 服务已启动%RESET%
    ) else (
        echo %RED%    × MySQL服务未找到，请先运行 init-mysql.bat%RESET%
        pause
        exit /b 1
    )
)

:: 检查端口占用
echo.
echo %CYAN%[2/4] 检查端口占用...%RESET%
netstat -ano | findstr ":8080" >nul 2>&1
if %errorlevel% equ 0 (
    echo %YELLOW%    ! 端口8080已被占用，正在释放...%RESET%
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080"') do (
        taskkill /F /PID %%a >nul 2>&1
    )
    timeout /t 2 >nul
)
echo %GREEN%    √ 后端端口8080可用%RESET%

netstat -ano | findstr ":5173" >nul 2>&1
if %errorlevel% equ 0 (
    echo %YELLOW%    ! 端口5173已被占用，正在释放...%RESET%
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":5173"') do (
        taskkill /F /PID %%a >nul 2>&1
    )
    timeout /t 2 >nul
)
echo %GREEN%    √ 前端端口5173可用%RESET%

:: 启动后端服务
echo.
echo %CYAN%[3/4] 启动后端服务...%RESET%
cd /d "%PROJECT_DIR%\backend"
start "Scheduling Backend" cmd /c "mvn spring-boot:run -pl scheduling-api -Dspring-boot.run.profiles=mysql -DskipTests"
echo %GREEN%    √ 后端服务启动中...%RESET%
echo %YELLOW%    请等待约15秒让后端完全启动%RESET%

:: 等待后端启动
timeout /t 15 >nul

:: 启动前端服务
echo.
echo %CYAN%[4/4] 启动前端服务...%RESET%
cd /d "%PROJECT_DIR%\frontend"
start "Scheduling Frontend" cmd /c "npm run dev"
echo %GREEN%    √ 前端服务启动中...%RESET%

:: 等待前端启动
timeout /t 5 >nul

echo.
echo ════════════════════════════════════════════════════════════════
echo  %GREEN%√ 系统启动完成！%RESET%
echo ════════════════════════════════════════════════════════════════
echo.
echo  访问地址:
echo  ─────────────────────────────────────────────────────────────
echo  前端界面: %CYAN%http://localhost:5173%RESET%
echo  后端API:  %CYAN%http://localhost:8080%RESET%
echo  API文档:  %CYAN%http://localhost:8080/swagger-ui.html%RESET%
echo.
echo  测试账号:
echo  ─────────────────────────────────────────────────────────────
echo  用户名: admin
echo  密码: 123456
echo ════════════════════════════════════════════════════════════════
echo.
echo %YELLOW%提示: 关闭此窗口不会停止服务%RESET%
echo %YELLOW%如需停止服务，请关闭后端和前端的命令窗口%RESET%
echo.

:: 自动打开浏览器
timeout /t 3 >nul
start http://localhost:5173

pause
