# =============================================================================
#  方式四（前台版）：部署到本机 Tomcat 并在当前窗口运行
#
#  一个窗口 = 一个服务：窗口里能看到日志，关掉窗口即停止。
#  用法：powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\run-main-tomcat.ps1
# =============================================================================
param(
    [string]$Jdk = '',
    [string]$Tomcat = '',
    [switch]$NoDeploy
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'env.ps1')

try {
    $Jdk = Resolve-Jdk $Jdk
    $Tomcat = Resolve-Tomcat $Tomcat
} catch {
    Write-Host ("!! " + $_.Exception.Message) -ForegroundColor Red
    Write-Host "按任意键退出..." -ForegroundColor Yellow
    $null = $Host.UI.RawUI.ReadKey('NoEcho,IncludeKeyDown')
    exit 1
}

$root = Split-Path $PSScriptRoot -Parent
$war = Join-Path $root 'dist\labkb.war'

if (-not $NoDeploy) {
    if (-not (Test-Path $war)) {
        Write-Host "!! 没找到 $war，请先运行 build.ps1" -ForegroundColor Red
        $null = $Host.UI.RawUI.ReadKey('NoEcho,IncludeKeyDown')
        exit 1
    }
    $exploded = Join-Path $Tomcat 'webapps\labkb'
    if (Test-Path $exploded) { Remove-Item $exploded -Recurse -Force }
    Copy-Item $war (Join-Path $Tomcat 'webapps\labkb.war') -Force
    Write-Host "已部署：$(Join-Path $Tomcat 'webapps\labkb.war')"
}

$env:JAVA_HOME = $Jdk
$env:CATALINA_HOME = $Tomcat
$env:CATALINA_BASE = $Tomcat
$env:JAVA_OPTS = '-Dfile.encoding=UTF-8'
$env:CATALINA_OPTS = '-Dfile.encoding=UTF-8'

Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "  校园实验设备借用平台" -ForegroundColor Cyan
Write-Host "  访问地址: http://localhost:8080/labkb/" -ForegroundColor Cyan
Write-Host "  演示账号: admin / teacher1 / student1   密码 123456" -ForegroundColor Cyan
Write-Host "  这个窗口就是服务本身，关闭窗口 = 停止服务（Ctrl+C 亦可）" -ForegroundColor Yellow
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""

# 前台运行：日志直接打在当前窗口
& (Join-Path $Tomcat 'bin\catalina.bat') run

Write-Host ""
Write-Host "Tomcat 已退出。" -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey('NoEcho,IncludeKeyDown')
