@echo off
rem 双击启动：前台运行，窗口里能看到日志；关闭本窗口即停止服务
cd /d "%~dp0"
title 校园实验设备借用平台 - Tomcat
echo ============================================================
echo   校园实验设备借用平台
echo   启动完成后访问: http://localhost:8080/labkb/
echo   演示账号: admin / teacher1 / student1   密码 123456
echo   关闭本窗口 = 停止服务（请勿直接结束 java 进程）
echo ============================================================
echo.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0run.ps1"
echo.
echo 服务已退出，按任意键关闭窗口。
pause >nul
