# =============================================================================
#  后台启动 Tomcat（脱离当前会话，关掉终端 / 关闭本工具都不会停）
#
#  用法：
#    powershell -NoProfile -ExecutionPolicy Bypass -File .\start-bg.ps1
#
#  原理：生成 start-console.cmd，再用 WMI 创建进程，父进程是 WmiPrvSE，
#        不在当前终端/任务的进程树里，因此不会被一起回收。
#  日志：runtime\tomcat-base\logs\console.log
#  停止：powershell -NoProfile -ExecutionPolicy Bypass -File .\stop.ps1
# =============================================================================
param(
    # 留空则自动探测（Tomcat/JDK 可能被移动，见 tools\env.ps1）
    [string]$Jdk = '',
    [string]$Tomcat = '',
    [string]$Base = (Join-Path $PSScriptRoot 'runtime\tomcat-base'),
    [int]$TimeoutSeconds = 120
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
$root = $PSScriptRoot
$health = 'http://127.0.0.1:8080/labkb/api/health'

# 已经在跑就不再重复启动
try {
    $r = Invoke-WebRequest -Uri $health -UseBasicParsing -TimeoutSec 3
    if ($r.StatusCode -eq 200) {
        Write-Host "服务已在运行：http://localhost:8080/labkb/" -ForegroundColor Green
        exit 0
    }
} catch {
    # 没起来，继续
}

foreach ($d in @('conf', 'logs', 'temp', 'work', 'webapps', 'labkb-data')) {
    New-Item -ItemType Directory -Force -Path (Join-Path $Base $d) | Out-Null
}
if (-not (Test-Path (Join-Path $Base 'conf\server.xml'))) {
    Copy-Item (Join-Path $Tomcat 'conf\*') (Join-Path $Base 'conf') -Recurse -Force
}

# WAR 按需更新
$war = Join-Path $root 'dist\labkb.war'
if (-not (Test-Path $war)) {
    Write-Host "!! 没找到 $war，请先运行 build.ps1" -ForegroundColor Red
    exit 1
}
$exploded = Join-Path $Base 'webapps\labkb'
if (Test-Path $exploded) { Remove-Item $exploded -Recurse -Force }
Copy-Item $war (Join-Path $Base 'webapps\labkb.war') -Force

# 生成启动用的 cmd：环境变量写死，不依赖调用方
$cmdFile = Join-Path $Base 'start-console.cmd'
$logFile = Join-Path $Base 'logs\console.log'
$lines = @(
    '@echo off',
    ('set "JAVA_HOME=' + $Jdk + '"'),
    ('set "CATALINA_HOME=' + $Tomcat + '"'),
    ('set "CATALINA_BASE=' + $Base + '"'),
    'set "JAVA_OPTS=-Dfile.encoding=UTF-8"',
    'set "CATALINA_OPTS=-Dfile.encoding=UTF-8"',
    ('call "' + $Tomcat + '\bin\catalina.bat" run >> "' + $logFile + '" 2>&1')
)
[System.IO.File]::WriteAllLines($cmdFile, [string[]]$lines, (New-Object System.Text.UTF8Encoding($false)))

Write-Host "正在后台启动 Tomcat（脱离当前会话）..."
$created = $false
try {
    $res = Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{
        CommandLine = 'cmd.exe /c ' + $cmdFile
    }
    if ($res.ReturnValue -eq 0) {
        Write-Host "  已通过 WMI 启动，PID = $($res.ProcessId)"
        $created = $true
    } else {
        Write-Host "  WMI 启动失败（ReturnValue=$($res.ReturnValue)），改用 Start-Process" -ForegroundColor Yellow
    }
} catch {
    Write-Host "  WMI 不可用（$($_.Exception.Message)），改用 Start-Process" -ForegroundColor Yellow
}

if (-not $created) {
    Start-Process -FilePath 'cmd.exe' -ArgumentList '/c', $cmdFile -WindowStyle Hidden | Out-Null
    Write-Host "  已通过 Start-Process 启动（注意：关闭本终端可能一并停止）"
}

Write-Host "等待应用就绪 ..."
$deadline = (Get-Date).AddSeconds($TimeoutSeconds)
while ((Get-Date) -lt $deadline) {
    Start-Sleep -Seconds 2
    try {
        $r = Invoke-WebRequest -Uri $health -UseBasicParsing -TimeoutSec 3
        if ($r.StatusCode -eq 200) {
            Write-Host ""
            Write-Host "启动成功：" -ForegroundColor Green
            Write-Host "  应用     http://localhost:8080/labkb/"
            Write-Host "  健康检查 $health"
            Write-Host "  控制台   $logFile"
            Write-Host "  停止     powershell -NoProfile -ExecutionPolicy Bypass -File .\stop.ps1"
            exit 0
        }
    } catch {
        # 继续等
    }
}

Write-Host "!! 等待 $TimeoutSeconds 秒仍未就绪，请查看日志：$logFile" -ForegroundColor Red
Get-Content $logFile -Tail 25 -ErrorAction SilentlyContinue
exit 1
