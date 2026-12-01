# =============================================================================
#  停止本机 Tomcat（E 盘那份）
#  用法：powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\stop-main-tomcat.ps1
# =============================================================================
param([string]$Tomcat = '')

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'env.ps1')

$Tomcat = Resolve-Tomcat $Tomcat
$env:JAVA_HOME = Resolve-Jdk ''
$env:CATALINA_HOME = $Tomcat
$env:CATALINA_BASE = $Tomcat

& (Join-Path $Tomcat 'bin\shutdown.bat')
Write-Host "已发送关闭指令。"
