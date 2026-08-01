# NovaPlay Companion Domain Phase 06 - Code Generator
$ErrorActionPreference = "Stop"
$Root = "E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-companion"
$ApiRoot = "$Root\novaplay-module-companion-api\src\main\java\com\novaplay\module\companion"
$BizRoot = "$Root\novaplay-module-companion-biz\src\main\java\com\novaplay\module\companion"
$TestRoot = "$Root\novaplay-module-companion-biz\src\test\java\com\novaplay\module\companion"
$ResRoot = "$Root\novaplay-module-companion-biz\src\main\resources"

function Write-Utf8($Path, $Content) {
    $dir = Split-Path $Path -Parent
    if ($dir -and -not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
    [System.IO.File]::WriteAllText($Path, $Content.TrimStart(), [System.Text.UTF8Encoding]::new($false))
}

# This script generates the companion module source files.
# Run from repo root: powershell -File scripts/generate-companion-phase06.ps1

Write-Host "Generating Companion Domain Phase 06..."

# Files will be written by the embedded generator below
& "$PSScriptRoot\generate-companion-phase06-files.ps1"

Write-Host "Done."
