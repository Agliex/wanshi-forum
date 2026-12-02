$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$frontend = Join-Path $root 'frontend'
$static = Join-Path $root 'src\main\resources\static'

Write-Host "[build] 1/3 构建前端 ..." -ForegroundColor Cyan
Push-Location $frontend
try {
    npm.cmd install --no-audit --no-fund
    npm.cmd run build
} finally {
    Pop-Location
}

Write-Host "[build] 2/3 拷贝 dist 到后端 static ..." -ForegroundColor Cyan
if (-not $static.EndsWith('src\main\resources\static')) {
    throw "静态目录路径异常：$static"
}
New-Item -ItemType Directory -Force -Path $static | Out-Null
Get-ChildItem -Path $static -Force | Remove-Item -Recurse -Force
Copy-Item -Path (Join-Path $frontend 'dist\*') -Destination $static -Recurse -Force

Write-Host "[build] 3/3 打包后端 jar ..." -ForegroundColor Cyan
Push-Location $root
try {
    .\mvnw.cmd -B clean package
} finally {
    Pop-Location
}

$jar = Get-ChildItem -Path (Join-Path $root 'target') -Filter 'wanshi-forum-*.jar' |
    Where-Object { $_.Name -notlike '*.original' } |
    Select-Object -First 1
Write-Host "[build] 完成：$($jar.FullName)" -ForegroundColor Green
Write-Host "[build] 运行：java -jar `"$($jar.FullName)`" --spring.profiles.active=demo"
