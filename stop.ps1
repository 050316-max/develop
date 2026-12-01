# =============================================================================
#  停止 Tomcat（优雅关闭，避免 H2 数据库出现 read only 状态）
#
#  用法：powershell -NoProfile -ExecutionPolicy Bypass -File .\stop.ps1
# =============================================================================
param(
    [string]$Jdk = '',
    [string]$Tomcat = '',
    [string]$Base = (Join-Path $PSScriptRoot 'runtime\tomcat-base')
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'tools\env.ps1')
try {
    $Tomcat = Resolve-Tomcat $Tomcat
    $Jdk = Resolve-Jdk $Jdk
} catch {
    Write-Host ("!! " + $_.Exception.Message) -ForegroundColor Red
    exit 1
}

$env:JAVA_HOME = $Jdk
$env:CATALINA_HOME = $Tomcat
$env:CATALINA_BASE = $Base
$env:JAVA_OPTS = '-Dfile.encoding=UTF-8'

& (Join-Path $Tomcat 'bin\shutdown.bat') | Out-Null
Write-Host "已发送关闭指令，等待进程退出 ..."

for ($i = 0; $i -lt 15; $i++) {
    Start-Sleep -Seconds 1
    $alive = Get-Process java -ErrorAction SilentlyContinue
    if (-not $alive) {
        Write-Host "已停止。" -ForegroundColor Green
        exit 0
    }
}

Write-Host "15 秒内未退出，强制结束 java 进程（下次启动若报 read only，删除 runtime\tomcat-base\labkb-data 即可）。" -ForegroundColor Yellow
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force
