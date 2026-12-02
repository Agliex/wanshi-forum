param(
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = 'Stop'
$script:pass = 0
$script:fail = 0
$script:results = @()

function Check([string]$name, [scriptblock]$action) {
    try {
        & $action
        $script:pass++
        $script:results += [pscustomobject]@{ No = $script:pass + $script:fail; Result = 'PASS'; Case = $name }
        Write-Host ("PASS  " + $name) -ForegroundColor Green
    } catch {
        $script:fail++
        $script:results += [pscustomobject]@{ No = $script:pass + $script:fail; Result = 'FAIL'; Case = $name }
        Write-Host ("FAIL  " + $name + " :: " + $_.Exception.Message) -ForegroundColor Red
    }
}

function Post-Json([string]$path, $body, [string]$token) {
    $headers = @{}
    if ($token) { $headers['Authorization'] = "Bearer $token" }
    $json = $body | ConvertTo-Json -Depth 5
    return Invoke-RestMethod -Uri ($BaseUrl + $path) -Method Post -Headers $headers `
        -ContentType 'application/json; charset=utf-8' `
        -Body ([Text.Encoding]::UTF8.GetBytes($json)) -TimeoutSec 20
}

function Get-Json([string]$path, [string]$token) {
    $headers = @{}
    if ($token) { $headers['Authorization'] = "Bearer $token" }
    return Invoke-RestMethod -Uri ($BaseUrl + $path) -Headers $headers -TimeoutSec 20
}

function Expect-Status([scriptblock]$action, [int]$status) {
    try {
        & $action | Out-Null
        throw "期望 HTTP $status，实际成功"
    } catch {
        $actual = $_.Exception.Response.StatusCode.value__
        if ($actual -ne $status) { throw "期望 HTTP $status，实际 $actual" }
    }
}

Write-Host "=== 万事论坛 v1.0 验收用例（20 条）===" -ForegroundColor Cyan
Write-Host "BaseUrl: $BaseUrl`n"

$suffix = [DateTimeOffset]::Now.ToUnixTimeSeconds()
$newUser = "acc$suffix"
$newPass = "pass1234"
$token = $null
$adminToken = $null
$postId = $null
$reportId = $null
$accUserId = $null

Check '01 首页返回 200 且包含站点标题' {
    $client = New-Object System.Net.WebClient
    $bytes = $client.DownloadData($BaseUrl)
    $html = [Text.Encoding]::UTF8.GetString($bytes)
    if ($html -notmatch '万事论坛') { throw '首页未包含站点标题' }
    if ($html -notmatch 'id="app"') { throw '首页缺少 SPA 挂载点' }
}

Check '02 注册新用户成功并返回 token' {
    $r = Post-Json '/api/auth/register' @{ username = $newUser; password = $newPass; nickname = '验收用户' }
    if (-not $r.token) { throw '未返回 token' }
    $script:token = $r.token
    $script:accUserId = $r.user.id
}

Check '03 登录成功并返回 token' {
    $r = Post-Json '/api/auth/login' @{ username = $newUser; password = $newPass }
    if (-not $r.token) { throw '未返回 token' }
}

Check '04 未登录访问 /api/auth/me 返回 401' {
    Expect-Status { Invoke-RestMethod -Uri ($BaseUrl + '/api/auth/me') -TimeoutSec 15 } 401
}

Check '05 游客可浏览 4 个版块' {
    $r = Get-Json '/api/boards'
    if ($r.Count -ne 4) { throw "版块数量=$($r.Count)" }
}

Check '06 版块内帖子分页返回不超过 20 条' {
    $r = Get-Json '/api/boards/1/posts?page=0&size=20'
    if ($r.items.Count -gt 20) { throw '单页超过 20 条' }
}

Check '07 帖子详情返回 Markdown 渲染后的 HTML' {
    $r = Get-Json '/api/posts/1'
    if (-not $r.contentHtml) { throw '无 contentHtml' }
}

Check '08 帖子内容 XSS 已被消毒' {
    $r = Get-Json '/api/posts/1'
    if ($r.contentHtml -match '<script') { throw '存在 script 标签' }
}

Check '09 短标题发帖返回 400' {
    Expect-Status {
        Post-Json '/api/posts' @{ boardId = 4; title = '短'; contentMd = '正文内容足够长用于校验测试。' } $token
    } 400
}

Check '10 发帖成功并返回 id' {
    $r = Post-Json '/api/posts' @{ boardId = 4; title = '验收测试帖子标题'; contentMd = '这是验收脚本创建的帖子正文，包含 **Markdown**。'; tags = @('验收') } $token
    if (-not $r.id) { throw '未返回帖子 id' }
    $script:postId = $r.id
}

Check '11 回复楼层从 1 开始' {
    $r = Post-Json "/api/posts/$($script:postId)/replies" @{ contentMd = '验收回复内容' } $token
    if ($r.floorNo -ne 1) { throw "floorNo=$($r.floorNo)" }
}

Check '12 非作者编辑帖子返回 403' {
    $other = Post-Json '/api/auth/login' @{ username = 'bob'; password = 'demo1234' }
    Expect-Status {
        Invoke-RestMethod -Uri ($BaseUrl + "/api/posts/$($script:postId)") -Method Patch `
            -Headers @{ Authorization = "Bearer $($other.token)" } `
            -ContentType 'application/json; charset=utf-8' `
            -Body ([Text.Encoding]::UTF8.GetBytes((@{ title = '越权修改标题'; contentMd = '越权修改正文内容测试。' } | ConvertTo-Json))) -TimeoutSec 15
    } 403
}

Check '13 搜索命中标题关键词' {
    $r = Get-Json '/api/search?q=验收测试'
    if ($r.total -lt 1) { throw "total=$($r.total)" }
}

Check '14 搜索空关键词返回 400' {
    Expect-Status { Invoke-RestMethod -Uri ($BaseUrl + '/api/search?q=') -TimeoutSec 15 } 400
}

Check '15 点赞幂等（两次计数不变）' {
    $a = Post-Json "/api/posts/$($script:postId)/like" @{} $token
    $b = Post-Json "/api/posts/$($script:postId)/like" @{} $token
    if ($a.likeCount -ne $b.likeCount) { throw "计数变化 $($a.likeCount) -> $($b.likeCount)" }
}

Check '16 被回复者收到未读通知' {
    $alice = Post-Json '/api/auth/login' @{ username = 'alice'; password = 'demo1234' }
    $before = (Get-Json '/api/notifications/unread-count' $alice.token).count
    Post-Json "/api/posts/$($script:postId)/replies" @{ contentMd = '第二条回复触发通知' } $alice.token | Out-Null
    $after = (Get-Json '/api/notifications/unread-count' $token).count
    if ($after -lt 1) { throw "通知数=$after（before=$before）" }
}

Check '17 普通用户置顶返回 403' {
    Expect-Status {
        Invoke-RestMethod -Uri ($BaseUrl + "/api/posts/$($script:postId)/pin") -Method Patch `
            -Headers @{ Authorization = "Bearer $($script:token)" } -ContentType 'application/json' `
            -Body ([Text.Encoding]::UTF8.GetBytes('{"pinned":true}')) -TimeoutSec 15
    } 403
}

Check '18 举报帖子成功进入待处理' {
    $bob = Post-Json '/api/auth/login' @{ username = 'bob'; password = 'demo1234' }
    $r = Post-Json '/api/reports' @{ targetType = 'POST'; targetId = $script:postId; reason = 'SPAM'; detail = '验收脚本举报' } $bob.token
    if ($r.status -ne 'PENDING') { throw "status=$($r.status)" }
    $script:reportId = $r.id
}

Check '19 管理员处理举报为已解决' {
    $admin = Post-Json '/api/auth/login' @{ username = 'admin'; password = 'demo1234' }
    $r = Invoke-RestMethod -Uri ($BaseUrl + "/api/admin/reports/$($script:reportId)/handle") -Method Post `
        -Headers @{ Authorization = "Bearer $($admin.token)" } -ContentType 'application/json' `
        -Body ([Text.Encoding]::UTF8.GetBytes('{"status":"RESOLVED"}')) -TimeoutSec 15
    if ($r.status -ne 'RESOLVED') { throw "status=$($r.status)" }
}

Check '20 禁言用户发帖返回 403 且统计可读' {
    $admin = Post-Json '/api/auth/login' @{ username = 'admin'; password = 'demo1234' }
    Invoke-RestMethod -Uri ($BaseUrl + "/api/admin/users/$($script:accUserId)/mute") -Method Post `
        -Headers @{ Authorization = "Bearer $($admin.token)" } -ContentType 'application/json' `
        -Body ([Text.Encoding]::UTF8.GetBytes('{"muted":true}')) -TimeoutSec 15 | Out-Null
    Expect-Status {
        Post-Json '/api/posts' @{ boardId = 4; title = '禁言用户发帖测试'; contentMd = '该请求应被拒绝，因为用户已被禁言。' } $token
    } 403
    $stats = Get-Json '/api/stats'
    if ($stats.totalUsers -lt 1) { throw '统计异常' }
}

Write-Host "`n=== 结果 ===" -ForegroundColor Cyan
$script:results | Format-Table -AutoSize
Write-Host ("通过 " + $script:pass + " / 失败 " + $script:fail)
if ($script:fail -gt 0) { exit 1 }
