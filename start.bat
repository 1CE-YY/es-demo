@echo off
chcp 65001 >nul
echo =========================================
echo    ES Demo 项目启动脚本 (Windows)
echo =========================================
echo.

REM 检查Docker是否运行
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] Docker未运行，请先启动Docker Desktop
    pause
    exit /b 1
)

echo [1/5] 检查Docker环境... ✓
echo.

REM 启动Elasticsearch和Kibana
echo [2/5] 启动Elasticsearch和Kibana...
docker-compose up -d
echo.

REM 等待ES启动
echo [3/5] 等待Elasticsearch启动...
set /a count=0
:wait_loop
if %count% geq 30 (
    echo [警告] Elasticsearch启动超时
    goto continue
)
curl -s http://localhost:9200/_cluster/health >nul 2>&1
if %errorlevel% equ 0 (
    echo Elasticsearch已就绪! ✓
    goto continue
)
set /a count=%count%+1
echo 等待中... (%count%/30)
timeout /t 2 >nul
goto wait_loop

:continue
echo.

REM 检查ES健康状态
echo [4/5] 检查Elasticsearch健康状态...
for /f "tokens=3 delims=, " %%a in ('curl -s http://localhost:9200/_cluster/health?pretty=true ^| findstr "status"') do set HEALTH=%%a
echo ES集群状态: %HEALTH%
echo.

REM 启动Spring Boot应用
echo [5/5] 启动Spring Boot应用...
cd backend
echo 当前目录: %CD%
echo 执行: mvn spring-boot:run
echo.

mvn spring-boot:run

pause
