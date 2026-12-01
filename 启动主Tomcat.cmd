@echo off
rem 方式四：部署到本机 Tomcat 并在本窗口前台运行
rem 这个窗口就是服务，关闭窗口即停止
cd /d "%~dp0"
title 校园实验设备借用平台 - Tomcat 8080
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\run-main-tomcat.ps1"