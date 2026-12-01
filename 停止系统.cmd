@echo off
rem 优雅停止服务（先让 Tomcat 正常关闭，避免数据库只读）
cd /d "%~dp0"
title 校园实验设备借用平台 - 停止
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0stop.ps1"
echo.
echo 按任意键关闭窗口。
pause >nul
