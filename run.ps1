# =============================================================================
#  启动 Tomcat（前台运行，Ctrl + C 停止）
#
#  用法（PowerShell 默认禁止运行脚本，用下面的方式）：
#    powershell -NoProfile -ExecutionPolicy Bypass -File .\run.ps1
#    或先执行：Set-ExecutionPolicy -Scope Process Bypass
#
#  默认启动一个"独立实例"：CATALINA_BASE 放在 .\runtime\tomcat-base，
#  只加载本项目的 labkb.war，不会动你现有 Tomcat 的 webapps。
#  想把应用部署到现有 Tomcat，直接：.\build.ps1 -Deploy
#
#  说明：PATH 上的 java 可能是旧版 JRE，本脚本显式使用 JAVA_HOME 指定的 JDK；
#        Tomcat 11 需要 Java 17 及以上。
# =============================================================================
param(
    # 留空则自动探测（Tomcat/JDK 可能被移动，见 tools\env.ps1）
    [string]$Jdk = '',
    [string]$Tomcat = '',
    [string]$Base = (Join-Path $PSScriptRoot 'runtime\tomcat-base'),
    [string]$AppName = 'labkb',
    [switch]$UseMainTomcat
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'tools\env.ps1')
try {
    $Jdk = Resolve-Jdk $Jdk
    $Tomcat = Resolve-Tomcat $Tomcat
} catch {
    Write-Host ("!! " + $_.Exception.Message) -ForegroundColor Red
    exit 1
}

if (-not (Test-Path (Join-Path $Jdk 'bin\java.exe'))) {
    Write-Host "!! 找不到 JDK：$Jdk（用 -Jdk 指定）" -ForegroundColor Red
    exit 1
}
if (-not (Test-Path (Join-Path $Tomcat 'bin\catalina.bat'))) {
    Write-Host "!! 找不到 Tomcat：$Tomcat（用 -Tomcat 指定）" -ForegroundColor Red
    exit 1
}

$war = Join-Path $PSScriptRoot "dist\$AppName.war"
if (-not (Test-Path $war)) {
    Write-Host "!! 没找到 $war ，请先运行 build.ps1" -ForegroundColor Red
    exit 1
}

$env:JAVA_HOME = $Jdk
$env:CATALINA_HOME = $Tomcat
$env:JAVA_OPTS = '-Dfile.encoding=UTF-8'
$env:CATALINA_OPTS = '-Dfile.encoding=UTF-8'

if ($UseMainTomcat) {
    # 直接部署到你现有的 Tomcat
    $env:CATALINA_BASE = $Tomcat
    $exploded = Join-Path $Tomcat "webapps\$AppName"
    if (Test-Path $exploded) { Remove-Item $exploded -Recurse -Force }
    Copy-Item $war (Join-Path $Tomcat "webapps\$AppName.war") -Force
    Write-Host "已部署到现有 Tomcat：$Tomcat\webapps\$AppName.war"
} else {
    # 独立实例：所有写操作都落在项目目录内，不影响现有 Tomcat
    $env:CATALINA_BASE = $Base
    foreach ($d in @('conf', 'logs', 'temp', 'work', 'webapps', 'labkb-data')) {
        New-Item -ItemType Directory -Force -Path (Join-Path $Base $d) | Out-Null
    }
    if (-not (Test-Path (Join-Path $Base 'conf\server.xml'))) {
        Copy-Item (Join-Path $Tomcat 'conf\*') (Join-Path $Base 'conf') -Recurse -Force
    }
    $exploded = Join-Path $Base "webapps\$AppName"
    if (Test-Path $exploded) { Remove-Item $exploded -Recurse -Force }
    Copy-Item $war (Join-Path $Base "webapps\$AppName.war") -Force
    Write-Host "独立实例：CATALINA_BASE = $Base"
}

Write-Host "JAVA_HOME             = $env:JAVA_HOME"
Write-Host "CATALINA_HOME         = $env:CATALINA_HOME"
Write-Host "CATALINA_BASE         = $env:CATALINA_BASE"
Write-Host "应用地址              = http://localhost:8080/$AppName/"
Write-Host "健康检查              = http://localhost:8080/$AppName/api/health"
Write-Host "内嵌数据库            = $env:CATALINA_BASE\labkb-data"
Write-Host ""

& (Join-Path $Tomcat 'bin\catalina.bat') run
