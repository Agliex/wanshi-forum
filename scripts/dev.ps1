param(
    [switch]$BackendOnly,
    [switch]$FrontendOnly
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot

if (-not $FrontendOnly) {
    Write-Host "[dev] 启动后端 http://localhost:8080 ..." -ForegroundColor Cyan
    Start-Process -FilePath (Join-Path $root 'mvnw.cmd') -ArgumentList 'spring-boot:run' -WorkingDirectory $root
}

if (-not $BackendOnly) {
    Write-Host "[dev] 启动前端 http://localhost:5173 ..." -ForegroundColor Cyan
    Start-Process -FilePath 'npm.cmd' -ArgumentList 'run', 'dev' -WorkingDirectory (Join-Path $root 'frontend')
}

Write-Host "[dev] 已启动。前端访问 http://localhost:5173 ，接口代理到 8080。" -ForegroundColor Green
