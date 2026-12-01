# =============================================================================
#  方式四：把 WAR 部署到本机 Tomcat（E 盘那份）并启动它
#
#  用法：powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\start-main-tomcat.ps1
#  说明：会自动探测 JDK/Tomcat 位置，复制最新 WAR 到 webapps，再调用 startup.bat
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
    exit 1
}

$root = Split-Path $PSScriptRoot -Parent
$war = Join-Path $root 'dist\labkb.war'
$target = Join-Path $Tomcat 'webapps\labkb.war'

if (-not $NoDeploy) {
    if (-not (Test-Path $war)) {
        Write-Host "!! 没找到 $war，请先运行 build.ps1" -ForegroundColor Red
        exit 1
    }
    $exploded = Join-Path $Tomcat 'webapps\labkb'
    if (Test-Path $exploded) { Remove-Item $exploded -Recurse -Force }
    Copy-Item $war $target -Force
    Write-Host "已部署：$target"
}

$env:JAVA_HOME = $Jdk
$env:CATALINA_HOME = $Tomcat
$env:CATALINA_BASE = $Tomcat
$env:JAVA_OPTS = '-Dfile.encoding=UTF-8'

Write-Host "启动 Tomcat：$Tomcat"
& (Join-Path $Tomcat 'bin\startup.bat')
Write-Host "等待应用就绪 ..."

for ($i = 0; $i -lt 30; $i++) {
    Start-Sleep -Seconds 2
    try {
        $r = Invoke-WebRequest 'http://127.0.0.1:8080/labkb/api/health' -UseBasicParsing -TimeoutSec 3
        if ($r.StatusCode -eq 200) {
            Write-Host ""
            Write-Host "启动成功：http://localhost:8080/labkb/" -ForegroundColor Green
            Write-Host ("数据目录：" + (Join-Path $Tomcat 'labkb-data'))
            Write-Host ("日志目录：" + (Join-Path $Tomcat 'logs'))
            exit 0
        }
    } catch {
        # 继续等
    }
}

Write-Host "已发出启动命令，但 60 秒内未就绪，请查看日志：" -ForegroundColor Yellow
Write-Host ("  " + (Join-Path $Tomcat 'logs\localhost.*.log'))
exit 1
