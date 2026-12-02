$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$data = Join-Path $root 'data'
if (-not $data.EndsWith('\data')) {
    throw "数据目录路径异常：$data"
}
if (Test-Path $data) {
    Remove-Item -Path $data -Recurse -Force
    Write-Host "[reset] 已删除 $data" -ForegroundColor Yellow
} else {
    Write-Host "[reset] 数据目录不存在，无需删除" -ForegroundColor Yellow
}
Write-Host "[reset] 下次启动将重新执行 Flyway 迁移并载入种子数据。"
