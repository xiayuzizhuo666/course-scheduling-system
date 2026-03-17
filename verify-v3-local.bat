@echo off
setlocal
set "ROOT_DIR=%~dp0"

echo [V3 VERIFY] Step 1/5 Backend tests
call mvn clean test -f "%ROOT_DIR%backend\pom.xml" || exit /b 1

echo [V3 VERIFY] Step 2/5 Frontend build
call npm run build --prefix "%ROOT_DIR%frontend" || exit /b 1

echo [V3 VERIFY] Step 3/5 Backend health
curl -s -o NUL -w "%%{http_code}" http://127.0.0.1:8080/actuator/health > "%ROOT_DIR%tmp-v3-health.txt"
set /p HEALTH_CODE=<"%ROOT_DIR%tmp-v3-health.txt"
del /q "%ROOT_DIR%tmp-v3-health.txt" >nul 2>nul
if not "%HEALTH_CODE%"=="200" (
  echo [ERROR] Backend health failed, code=%HEALTH_CODE%
  exit /b 1
)

echo [V3 VERIFY] Step 4/5 Frontend health
curl -s -o NUL -w "%%{http_code}" http://127.0.0.1:5173 > "%ROOT_DIR%tmp-v3-front.txt"
set /p FRONT_CODE=<"%ROOT_DIR%tmp-v3-front.txt"
del /q "%ROOT_DIR%tmp-v3-front.txt" >nul 2>nul
if not "%FRONT_CODE%"=="200" (
  echo [ERROR] Frontend health failed, code=%FRONT_CODE%
  exit /b 1
)

echo [V3 VERIFY] Step 5/5 Core API flow
for /f "tokens=* delims=" %%i in ('curl -s -X POST http://127.0.0.1:8080/api/v1/auth/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"123456\"}"') do set LOGIN_RES=%%i
echo %LOGIN_RES% | findstr /c:"\"code\":200" >nul || (echo [ERROR] Login flow failed & exit /b 1)

echo [V3 VERIFY] PASSED
endlocal
