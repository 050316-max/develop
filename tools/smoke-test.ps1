# =============================================================================
#  冒烟测试：登录、页面渲染、借用全流程、智能问答、权限校验
#
#  用法：powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\smoke-test.ps1
#  前置：应用已启动，默认地址 http://127.0.0.1:8080/labkb
# =============================================================================
param(
    [string]$BaseUrl = 'http://127.0.0.1:8080/labkb'
)

$ErrorActionPreference = 'Stop'
$script:pass = 0
$script:fail = 0

function New-Session {
    return New-Object Microsoft.PowerShell.Commands.WebRequestSession
}

function Get-Page {
    param($Url, $S)
    Invoke-WebRequest -Uri $Url -WebSession $S -UseBasicParsing -TimeoutSec 25
}

function Post-Form {
    param($Url, $S, $Body)
    Invoke-WebRequest -Uri $Url -Method Post -Body $Body -WebSession $S -UseBasicParsing -TimeoutSec 25
}

function Check {
    param([string]$Name, [scriptblock]$Body)
    try {
        $ok = & $Body
        if ($ok) {
            $script:pass++
            Write-Host "  PASS  $Name" -ForegroundColor Green
        } else {
            $script:fail++
            Write-Host "  FAIL  $Name" -ForegroundColor Red
        }
    } catch {
        $script:fail++
        Write-Host "  FAIL  $Name  ->  $($_.Exception.Message)" -ForegroundColor Red
    }
}

function HasText {
    param($Resp, [string]$Text)
    return ($null -ne $Resp) -and ($Resp.Content -like "*$Text*")
}

function HasId {
    param($Resp, [string]$Action)
    $m = [regex]::Match($Resp.Content, 'action="[^"]*' + [regex]::Escape($Action) + '"[^>]*>\s*<input type="hidden" name="id" value="(\d+)"')
    if ($m.Success) { return [int]$m.Groups[1].Value }
    $m2 = [regex]::Match($Resp.Content, 'name="id" value="(\d+)"[^>]*>\s*<input type="hidden" name="backStatus"')
    if ($m2.Success) { return [int]$m2.Groups[1].Value }
    return 0
}

Write-Host "`n== 冒烟测试开始：$BaseUrl ==" -ForegroundColor Cyan

# ---------------------------------------------------------------- 1. 未登录访问
$anon = New-Session
Check '未登录访问工作台会被重定向到登录页' {
    $r = Get-Page "$BaseUrl/home" $anon
    HasText $r '登 录'
}

# ---------------------------------------------------------------- 2. 学生登录
$stu = New-Session
Check '学生登录成功并进入工作台' {
    $r = Post-Form "$BaseUrl/login" $stu @{ username = 'student1'; password = '123456'; next = '' }
    (HasText $r '工作台') -and (HasText $r '李明')
}

Check '设备列表渲染（含数字示波器）' {
    $r = Get-Page "$BaseUrl/equip" $stu
    (HasText $r '数字示波器') -and (HasText $r '可借')
}

Check '设备详情页含借用表单' {
    $r = Get-Page "$BaseUrl/equip/detail?id=1" $stu
    (HasText $r '申请借用') -and (HasText $r '预计归还时间')
}

Check '按关键词搜索设备' {
    $r = Get-Page "$BaseUrl/equip?kw=%E7%A4%BA%E6%B3%A2%E5%99%A8" $stu
    HasText $r '数字示波器'
}

Check '知识库列表' {
    $r = Get-Page "$BaseUrl/kb" $stu
    HasText $r '实验设备借用流程说明'
}

Check '知识库文章详情（正文渲染）' {
    $r = Get-Page "$BaseUrl/kb/detail?id=1" $stu
    (HasText $r '适用范围') -and (HasText $r '借用流程')
}

Check '侧边栏片段中文正常（.jspf 编码回归）' {
    # head.jspf 是静态 include 的片段，若容器按 ISO-8859-1 解析，
    # "实验设备中心" 会变成 "å®žéªŒ..." 这种乱码
    $r = Get-Page "$BaseUrl/home" $stu
    (HasText $r '实验设备中心') -and (-not $r.Content.Contains('å®ž')) -and (-not $r.Content.Contains('å·¥'))
}

Check '智能问答接口命中知识库' {
    $r = Post-Form "$BaseUrl/api/qa/ask" $stu @{ question = '怎么借用实验设备' }
    $json = $r.Content | ConvertFrom-Json
    ($json.code -eq 0) -and ($json.data.articleId -gt 0) -and ($json.data.answer -like '*借用*')
}

Check '智能问答接口对无关问题给出兜底' {
    $r = Post-Form "$BaseUrl/api/qa/ask" $stu @{ question = '今天食堂吃什么' }
    $json = $r.Content | ConvertFrom-Json
    ($json.code -eq 0) -and ($json.data.answer.Length -gt 0)
}

Check '问答页渲染' {
    $r = Get-Page "$BaseUrl/qa" $stu
    (HasText $r '智能问答') -and (HasText $r '热门提问')
}

Check '学生访问管理页被拒绝（403）' {
    try {
        Get-Page "$BaseUrl/admin/equip" $stu | Out-Null
        return $false
    } catch {
        return ($_.Exception.Response.StatusCode.value__ -eq 403)
    }
}

# ---------------------------------------------------------------- 3. 借用全流程
$newBorrowId = 0
Check '提交借用申请' {
    $start = (Get-Date).ToString('yyyy-MM-ddTHH:mm')
    $due = (Get-Date).AddDays(7).ToString('yyyy-MM-ddTHH:mm')
    $r = Post-Form "$BaseUrl/equip/apply" $stu @{
        equipmentId = '1'; quantity = '1'; startTime = $start; dueTime = $due; purpose = '冒烟测试-课程实验'
    }
    HasText $r '待审批'
}

# ---------------------------------------------------------------- 4. 管理员审批
$adm = New-Session
Check '管理员登录' {
    $r = Post-Form "$BaseUrl/login" $adm @{ username = 'admin'; password = '123456'; next = '' }
    (HasText $r '工作台') -and (HasText $r '系统管理员')
}

Check '审批中心列出待审批申请' {
    $r = Get-Page "$BaseUrl/admin/borrow?status=PENDING" $adm
    $script:newBorrowId = HasId $r '/approve'
    ($script:newBorrowId -gt 0) -and (HasText $r '待审批')
}

Check '审批通过并扣减库存' {
    if ($script:newBorrowId -le 0) { return $false }
    $r = Post-Form "$BaseUrl/admin/borrow/approve" $adm @{ id = "$($script:newBorrowId)"; backStatus = 'PENDING' }
    HasText $r '审批通过'
}

Check '确认领取后状态变为借用中' {
    if ($script:newBorrowId -le 0) { return $false }
    $r = Post-Form "$BaseUrl/admin/borrow/issue" $adm @{ id = "$($script:newBorrowId)"; backStatus = '' }
    HasText $r '已确认领取'
}

Check '学生端看到借用中记录' {
    $r = Get-Page "$BaseUrl/borrow/my" $stu
    HasText $r '数字示波器'
}

Check '归还设备并回补库存' {
    if ($script:newBorrowId -le 0) { return $false }
    $r = Post-Form "$BaseUrl/borrow/return" $stu @{ id = "$($script:newBorrowId)" }
    HasText $r '归还成功'
}

Check '归还后状态为已归还' {
    $r = Get-Page "$BaseUrl/borrow/detail?id=$($script:newBorrowId)" $stu
    HasText $r '已归还'
}

# ---------------------------------------------------------------- 5. 管理端页面
Check '设备管理页' {
    $r = Get-Page "$BaseUrl/admin/equip" $adm
    (HasText $r '设备管理') -and (HasText $r '新增设备')
}

Check '新增设备' {
    $code = 'EQ-T' + (Get-Random -Minimum 1000 -Maximum 9999)
    $r = Post-Form "$BaseUrl/admin/equip/save" $adm @{
        code = $code; name = '冒烟测试设备'; categoryId = '1'; brand = 'TEST'; model = 'T-1'
        location = '测试实验室'; totalQty = '5'; unit = '台'; status = 'AVAILABLE'; description = '自动化测试创建'
    }
    HasText $r '设备已新增'
}

Check '分类管理页' {
    $r = Get-Page "$BaseUrl/admin/equip/category" $adm
    (HasText $r '设备分类') -and (HasText $r '电子仪器')
}

Check '知识维护页' {
    $r = Get-Page "$BaseUrl/admin/kb" $adm
    (HasText $r '知识维护') -and (HasText $r '写新文章')
}

Check '新建知识库文章' {
    $r = Post-Form "$BaseUrl/admin/kb/save" $adm @{
        title = '冒烟测试文章'; category = '常见问题'; tags = '测试,自动化'
        summary = '由冒烟测试创建'; content = "第一段内容。`n`n第二段内容：借用期限为 14 天。"; status = 'PUBLISHED'
    }
    HasText $r '文章已创建'
}

Check '新文章进入问答索引' {
    $r = Post-Form "$BaseUrl/api/qa/ask" $adm @{ question = '冒烟测试文章讲什么' }
    $json = $r.Content | ConvertFrom-Json
    ($json.code -eq 0) -and ($json.data.title -like '*冒烟测试文章*')
}

Check '用户管理页' {
    $r = Get-Page "$BaseUrl/admin/user" $adm
    (HasText $r '用户管理') -and (HasText $r 'student1')
}

Check '统计看板页' {
    $r = Get-Page "$BaseUrl/admin/stats" $adm
    (HasText $r '数据统计') -and (HasText $r '借用状态分布')
}

Check '统计接口返回 JSON' {
    $r = Get-Page "$BaseUrl/api/stats/overview" $adm
    $json = $r.Content | ConvertFrom-Json
    ($json.code -eq 0) -and ($json.data.overview.equipmentTotal -gt 0)
}

Check '消息通知页与未读接口' {
    $r = Get-Page "$BaseUrl/notify" $adm
    $c = Get-Page "$BaseUrl/api/notify/count" $adm
    $json = $c.Content | ConvertFrom-Json
    (HasText $r '消息通知') -and ($json.code -eq 0)
}

Check '个人中心' {
    $r = Get-Page "$BaseUrl/profile" $adm
    (HasText $r '个人中心') -and (HasText $r '修改密码')
}

# ---------------------------------------------------------------- 6. 异常路径
Check '不存在的设备返回 404 页面' {
    try {
        Get-Page "$BaseUrl/equip/detail?id=999999" $adm | Out-Null
        return $false
    } catch {
        $resp = $_.Exception.Response
        return ($resp.StatusCode.value__ -eq 404)
    }
}

Check '健康检查接口' {
    $r = Get-Page "$BaseUrl/api/health" $adm
    $json = $r.Content | ConvertFrom-Json
    ($json.code -eq 0) -and ($json.data.db -eq 'up')
}

Check '注销后会话失效' {
    $r = Get-Page "$BaseUrl/logout" $adm
    $r2 = Get-Page "$BaseUrl/home" $adm
    HasText $r2 '登 录'
}

# ---------------------------------------------------------------- 7. 清理测试数据
$adm2 = New-Session
Post-Form "$BaseUrl/login" $adm2 @{ username = 'admin'; password = '123456'; next = '' } | Out-Null

$kbList = Get-Page "$BaseUrl/admin/kb?kw=%E5%86%92%E7%83%9F%E6%B5%8B%E8%AF%95" $adm2
foreach ($m in [regex]::Matches($kbList.Content, '/admin/kb/edit\?id=(\d+)')) {
    Post-Form "$BaseUrl/admin/kb/delete" $adm2 @{ id = $m.Groups[1].Value } | Out-Null
}
$eqList = Get-Page "$BaseUrl/admin/equip?kw=%E5%86%92%E7%83%9F%E6%B5%8B%E8%AF%95" $adm2
foreach ($m in [regex]::Matches($eqList.Content, '/admin/equip/edit\?id=(\d+)')) {
    Post-Form "$BaseUrl/admin/equip/delete" $adm2 @{ id = $m.Groups[1].Value } | Out-Null
}
Write-Host "  ----  已清理冒烟测试产生的设备与文章" -ForegroundColor DarkGray

Write-Host "`n== 结果：通过 $($script:pass) 项，失败 $($script:fail) 项 ==" -ForegroundColor Cyan
if ($script:fail -gt 0) { exit 1 }
exit 0
