# =============================================================================
#  校园实验设备借用平台（知识库 + 智能问答）—— 构建脚本
#  不依赖 Maven：直接用 JDK 的 javac / jar 编译打包 WAR
#
#  用法：
#    .\build.ps1                 # 只编译打包到 dist\labkb.war
#    .\build.ps1 -Deploy         # 编译打包并投放到 Tomcat 的 webapps
#    .\build.ps1 -Deploy -Clean  # 先清掉旧的已解压目录再投放
# =============================================================================
param(
    # 留空则自动探测（Tomcat/JDK 可能被移动，见 tools\env.ps1）
    [string]$Jdk = '',
    [string]$Tomcat = '',
    [string]$AppName = 'labkb',
    [switch]$Deploy,
    [switch]$Clean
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
$root   = $PSScriptRoot
$build  = Join-Path $root 'build'
$webapp = Join-Path $build 'webapp'
$classes= Join-Path $build 'classes'
$dist   = Join-Path $root 'dist'
$war    = Join-Path $dist "$AppName.war"

function Step($msg) { Write-Host "`n>> $msg" -ForegroundColor Cyan }
function Fail($msg) { Write-Host "!! $msg" -ForegroundColor Red; exit 1 }

# ---------- 0. 环境校验 -------------------------------------------------------
Step "校验工具链"
$javac = Join-Path $Jdk 'bin\javac.exe'
$jarExe= Join-Path $Jdk 'bin\jar.exe'
if (-not (Test-Path $javac)) { Fail "找不到 javac：$javac（用 -Jdk 指定 JDK 目录）" }
if (-not (Test-Path $jarExe)){ Fail "找不到 jar：$jarExe" }
if (-not (Test-Path (Join-Path $Tomcat 'lib\servlet-api.jar'))) {
    Fail "找不到 Tomcat：$Tomcat（用 -Tomcat 指定，需含 lib\servlet-api.jar）"
}
Write-Host "   JDK   : $Jdk"
Write-Host "   Tomcat: $Tomcat"

# ---------- 1. 找 H2 驱动 -----------------------------------------------------
Step "定位 H2 驱动"
$h2 = $null
$candidates = @()
if ($env:LAB_H2_JAR) { $candidates += $env:LAB_H2_JAR }

# 优先用仓库自带的 lib，保证 clone 下来就能编译（不依赖本机 .m2 缓存）
$bundled = Join-Path $root 'lib'
if (Test-Path $bundled) {
    $candidates += (Get-ChildItem $bundled -Filter 'h2-*.jar' -ErrorAction SilentlyContinue |
                    Where-Object { $_.Name -notmatch 'sources|javadoc' } |
                    Select-Object -ExpandProperty FullName)
}

foreach ($repo in @("$env:USERPROFILE\.m2\repository\com\h2database\h2", 'E:\Study\develop\h2')) {
    if (Test-Path $repo) {
        $candidates += (Get-ChildItem $repo -Recurse -Filter 'h2-*.jar' -ErrorAction SilentlyContinue |
                        Where-Object { $_.Name -notmatch 'sources|javadoc' } |
                        Sort-Object FullName -Descending | Select-Object -ExpandProperty FullName)
    }
}
foreach ($c in $candidates) { if ($c -and (Test-Path $c)) { $h2 = $c; break } }
if (-not $h2) { Fail "找不到 h2-*.jar。可把驱动放到 lib\ 下，或设置环境变量 LAB_H2_JAR" }
Write-Host "   H2    : $h2"

# ---------- 2. 清理 -----------------------------------------------------------
if ($Clean -and (Test-Path $build)) { Remove-Item $build -Recurse -Force }
New-Item -ItemType Directory -Force -Path $classes, $webapp, $dist | Out-Null
Remove-Item (Join-Path $classes '*') -Recurse -Force -ErrorAction SilentlyContinue

# ---------- 3. 编译 -----------------------------------------------------------
Step "编译 Java 源码"
$srcRoot = Join-Path $root 'src\main\java'
$sources = Get-ChildItem $srcRoot -Recurse -Filter '*.java' | Select-Object -ExpandProperty FullName
if (-not $sources) { Fail "src\main\java 下没有 Java 源码" }
Write-Host "   源码文件: $($sources.Count) 个"

$cp = @(
    (Join-Path $Tomcat 'lib\servlet-api.jar'),
    (Join-Path $Tomcat 'lib\jsp-api.jar'),
    (Join-Path $Tomcat 'lib\el-api.jar'),
    $h2
) -join ';'

$argFile = Join-Path $build 'javac.args'
# javac 的参数文件里反斜杠是转义符，路径统一改成正斜杠，否则 E:\untitled 会被吃掉
$cpArg = $cp.Replace('\', '/')
$outArg = $classes.Replace('\', '/')
$lines = @('-encoding', 'UTF-8', '--release', '17', '-nowarn', '-cp', ('"' + $cpArg + '"'), '-d', ('"' + $outArg + '"'))
$lines += $sources | ForEach-Object { '"' + $_.Replace('\', '/') + '"' }
# 用无 BOM 的 UTF-8 写参数文件：javac 不认 BOM，会把第一个参数读坏
[System.IO.File]::WriteAllLines($argFile, [string[]]$lines, (New-Object System.Text.UTF8Encoding($false)))

& $javac "@$argFile"
if ($LASTEXITCODE -ne 0) { Fail "编译失败（退出码 $LASTEXITCODE）" }
$classCount = (Get-ChildItem $classes -Recurse -Filter '*.class').Count
Write-Host "   生成 class: $classCount 个" -ForegroundColor Green

# ---------- 4. 组装 webapp ----------------------------------------------------
Step "组装 Web 应用目录"
$webSrc = Join-Path $root 'src\main\webapp'
Copy-Item (Join-Path $webSrc '*') $webapp -Recurse -Force
New-Item -ItemType Directory -Force -Path (Join-Path $webapp 'WEB-INF\classes'), (Join-Path $webapp 'WEB-INF\lib') | Out-Null
Copy-Item (Join-Path $classes '*') (Join-Path $webapp 'WEB-INF\classes') -Recurse -Force
Copy-Item $h2 (Join-Path $webapp 'WEB-INF\lib') -Force

# 资源文件（建表脚本等）随包发布，启动时由监听器从 classpath 读取
$resDir = Join-Path $root 'src\main\resources'
if (Test-Path $resDir) {
    Copy-Item (Join-Path $resDir '*') (Join-Path $webapp 'WEB-INF\classes') -Recurse -Force
}
# 兼容旧布局：sql 目录下的脚本也一并带上（不存在就跳过）
$sqlDir = Join-Path $root 'sql'
$dbRes  = Join-Path $webapp 'WEB-INF\classes\db'
New-Item -ItemType Directory -Force -Path $dbRes | Out-Null
if (Test-Path $sqlDir) {
    Copy-Item (Join-Path $sqlDir '*.sql') $dbRes -Force -ErrorAction SilentlyContinue
}

# ---------- 5. 打 WAR ---------------------------------------------------------
Step "打包 WAR"
if (Test-Path $war) { Remove-Item $war -Force }
& $jarExe --create --file $war -C $webapp .
if ($LASTEXITCODE -ne 0) { Fail "打包失败" }
$size = [math]::Round((Get-Item $war).Length / 1MB, 2)
Write-Host "   $war  ($size MB)" -ForegroundColor Green

# ---------- 6. 投放 -----------------------------------------------------------
if ($Deploy) {
    Step "部署到 Tomcat"
    $target  = Join-Path $Tomcat "webapps\$AppName.war"
    $exploded= Join-Path $Tomcat "webapps\$AppName"
    if (Test-Path $exploded) { Remove-Item $exploded -Recurse -Force }
    Copy-Item $war $target -Force
    Write-Host "   已复制到 $target" -ForegroundColor Green
    Write-Host "   启动：.\run.ps1   访问：http://localhost:8080/$AppName/"
}

Write-Host "`n构建完成。" -ForegroundColor Green
