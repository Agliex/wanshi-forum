$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$jar = Get-ChildItem -Path (Join-Path $root 'target') -Filter 'wanshi-forum-*.jar' |
    Where-Object { $_.Name -notlike '*.original' } |
    Select-Object -First 1
if (-not $jar) {
    throw "未找到 jar，请先执行 scripts/build.ps1"
}
Write-Host "[demo] 启动 $($jar.Name)，profile=demo，http://localhost:8080" -ForegroundColor Cyan
java -jar $jar.FullName --spring.profiles.active=demo
