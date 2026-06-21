@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

echo ============================================
echo   测试工具平台 - 一键启动
echo ============================================
echo.

REM ---- 0. 尝试启动 MySQL 服务（已运行或无权限则忽略）----
net start MySQL80 >nul 2>&1
if %errorlevel%==0 (echo [MySQL] 已启动) else (echo [MySQL] 已在运行或需手动启动，忽略)

REM ---- 1. 中心后端（端口 8080）----
echo [启动] 中心后端  http://localhost:8080/doc.html
start "TestTool-Server" /D "%~dp0server" cmd /k mvn spring-boot:run

REM ---- 2. 本地代理（端口 9527，ADB 功能用）----
echo [启动] 本地代理  http://127.0.0.1:9527/health
start "TestTool-Agent" /D "%~dp0agent" cmd /k mvn spring-boot:run

REM ---- 3. 前端（端口 5173）----
echo [启动] 前端页面  http://localhost:5173
start "TestTool-Web" /D "%~dp0web" cmd /k npm run dev

echo.
echo 三个服务已在独立窗口中启动，首次启动需编译/下载依赖，请耐心等待。
echo 约 30~60 秒后浏览器会自动打开登录页（默认 admin / admin123）。
echo 关闭服务请运行：一键关闭.bat
echo.

echo 正在等待前端就绪...
set /a tries=0
:waitloop
timeout /t 3 >nul
set /a tries+=1
netstat -ano | findstr /C:":5173 " | findstr LISTENING >nul 2>&1
if %errorlevel%==0 goto ready
if %tries% geq 20 goto ready
goto waitloop

:ready
start "" http://localhost:5173
echo 已打开浏览器。本窗口可关闭。
timeout /t 3 >nul
endlocal