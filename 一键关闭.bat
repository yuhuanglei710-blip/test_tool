@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ============================================
echo   测试工具平台 - 一键关闭
echo ============================================
echo.

REM ---- 1. 按端口结束监听进程（8080 后端 / 9527 代理 / 5173 前端）----
REM 注意 findstr /C: 精确匹配 ":端口 "，避免误杀 51730 等相近端口的进程
for %%P in (8080 9527 5173) do (
    set "found="
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr /C:":%%P " ^| findstr LISTENING') do (
        taskkill /F /PID %%a >nul 2>&1
        if !errorlevel!==0 (
            echo [关闭] 端口 %%P 进程 PID=%%a 已结束
            set "found=1"
        )
    )
    if not defined found echo [跳过] 端口 %%P 未发现运行中的服务
)

REM ---- 2. 关闭启动时打开的服务窗口（连同子进程）----
taskkill /F /T /FI "WINDOWTITLE eq TestTool-Server*" >nul 2>&1
taskkill /F /T /FI "WINDOWTITLE eq TestTool-Agent*"  >nul 2>&1
taskkill /F /T /FI "WINDOWTITLE eq TestTool-Web*"    >nul 2>&1

echo.
echo 已关闭。MySQL 服务未停止（其它程序可能在用），如需停止请手动执行：net stop MySQL80
echo.
timeout /t 3 >nul
endlocal