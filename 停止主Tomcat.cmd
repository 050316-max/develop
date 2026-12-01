@echo off
rem 停止本机 Tomcat
cd /d "%~dp0"
title 校园实验设备借用平台 - 停止本机 Tomcat
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\stop-main-tomcat.ps1"
echo.
pause >nul
