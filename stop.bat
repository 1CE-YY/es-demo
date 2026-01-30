@echo off
chcp 65001 >nul
echo =========================================
echo    ES Demo 项目停止脚本 (Windows)
echo =========================================
echo.

echo 停止Spring Boot应用...
for /f "tokens=2" %%a in ('tasklist ^| findstr "java.exe"') do (
    taskkill /F /PID %%a >nul 2>&1
)
if %errorlevel% equ 0 (
    echo Spring Boot应用已停止
) else (
    echo Spring Boot应用未运行
)
echo.

echo 停止Docker容器...
docker-compose down

echo.
echo 所有服务已停止 ✓
pause
