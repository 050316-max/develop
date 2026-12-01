@echo off
rem 后台启动：服务脱离窗口运行，启动完成后可以关闭本窗口
cd /d "%~dp0"
title 校园实验设备借用平台 - 后台启动
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0start-bg.ps1"
echo.
echo 按任意键关闭窗口（服务继续运行）。
pause >nul
