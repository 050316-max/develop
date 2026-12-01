# =============================================================================
#  运行环境探测：定位 JDK 与 Tomcat（被 build / run / start-bg / stop 复用）
#
#  为什么需要：Tomcat 或 JDK 可能被移动/改名（比如从 D 盘搬到 E 盘），
#  写死路径的脚本会莫名其妙"打不开"。这里按优先级自动找：
#    1. 显式参数（-Jdk / -Tomcat）
#    2. 环境变量 JAVA_HOME / CATALINA_HOME
#    3. 常见安装路径
#    4. 各盘扫描 apache-tomcat* 目录
# =============================================================================

function Resolve-Jdk {
    param([string]$Explicit)

    if ($Explicit -and (Test-Path (Join-Path $Explicit 'bin\javac.exe'))) {
        return (Resolve-Path $Explicit).Path
    }

    $cands = @()
    if ($env:JAVA_HOME) { $cands += $env:JAVA_HOME }
    $cands += @(
        'E:\Study\develop\jdk',
        'D:\Study\develop\jdk',
        'C:\Program Files\Java\jdk-17',
        'C:\Program Files\Java\jdk-21',
        'C:\Program Files\Eclipse Adoptium\jdk-17'
    )

    $roots = @(
        'E:\Study\develop',
        'D:\Study\develop',
        'C:\Program Files\Java',
        'C:\Program Files\Eclipse Adoptium'
    )
    foreach ($r in $roots) {
        if (Test-Path $r) {
            $hit = Get-ChildItem $r -Directory -ErrorAction SilentlyContinue |
                Where-Object { Test-Path (Join-Path $_.FullName 'bin\javac.exe') } |
                Sort-Object Name -Descending | Select-Object -First 1
            if ($hit) { $cands += $hit.FullName }
        }
    }

    foreach ($c in $cands) {
        if ($c -and (Test-Path (Join-Path $c 'bin\javac.exe'))) {
            return (Resolve-Path $c).Path
        }
    }
    throw "找不到 JDK（需要 17 及以上）。请用 -Jdk 指定，或设置环境变量 JAVA_HOME。"
}

function Resolve-Tomcat {
    param([string]$Explicit)

    # 完整性判断：catalina.bat（启动脚本）+ catalina.jar（核心库）都在才算可用
    $isOk = {
        param($p)
        $p -and (Test-Path (Join-Path $p 'bin\catalina.bat')) -and (Test-Path (Join-Path $p 'lib\catalina.jar'))
    }

    if (& $isOk $Explicit) { return (Resolve-Path $Explicit).Path }

    $cands = @()
    if ($env:CATALINA_HOME) { $cands += $env:CATALINA_HOME }
    $cands += @(
        'E:\apache-tomcat-11.0.22-windows-x64\apache-tomcat-11.0.22',
        'D:\apache-tomcat-11.0.22-windows-x64\apache-tomcat-11.0.22',
        'C:\apache-tomcat-11.0.22-windows-x64\apache-tomcat-11.0.22',
        'C:\Program Files\Apache Software Foundation\Tomcat 11.0'
    )
    foreach ($c in $cands) {
        if (& $isOk $c) { return (Resolve-Path $c).Path }
    }

    # 兜底：各盘扫 apache-tomcat* 目录（深度 3，够用且不慢）
    foreach ($drv in @('C:\', 'D:\', 'E:\', 'F:\')) {
        if (-not (Test-Path $drv)) { continue }
        $hit = Get-ChildItem $drv -Directory -Recurse -Depth 3 -Filter 'apache-tomcat*' -ErrorAction SilentlyContinue |
            Where-Object { (& $isOk $_.FullName) } | Select-Object -First 1
        if ($hit) { return $hit.FullName }
    }

    throw "找不到可用的 Tomcat（需要 bin\catalina.bat 和 lib\catalina.jar 同时存在）。请用 -Tomcat 指定。"
}
