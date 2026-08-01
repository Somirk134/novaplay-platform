# NovaPlay Services Module Scaffold Script
$ErrorActionPreference = "Stop"
$BackendRoot = Join-Path $PSScriptRoot "..\novaplay-services"
$ModulesRoot = Join-Path $BackendRoot "novaplay-modules"

$Domains = @(
    @{ Name = "auth"; Package = "auth" },
    @{ Name = "user"; Package = "user" },
    @{ Name = "game"; Package = "game" },
    @{ Name = "companion"; Package = "companion" },
    @{ Name = "studio"; Package = "studio" },
    @{ Name = "order"; Package = "order" },
    @{ Name = "payment"; Package = "payment" },
    @{ Name = "wallet"; Package = "wallet" },
    @{ Name = "marketing"; Package = "marketing" },
    @{ Name = "social"; Package = "social" },
    @{ Name = "governance"; Package = "governance" },
    @{ Name = "audit"; Package = "audit" },
    @{ Name = "notification"; Package = "notification" },
    @{ Name = "search"; Package = "search" },
    @{ Name = "operation"; Package = "operation" },
    @{ Name = "customer-service"; Package = "customerservice" },
    @{ Name = "risk"; Package = "risk" },
    @{ Name = "finance"; Package = "finance" },
    @{ Name = "analytics"; Package = "analytics" },
    @{ Name = "ai"; Package = "ai" },
    @{ Name = "open-platform"; Package = "openplatform" },
    @{ Name = "system"; Package = "system" }
)

$DddLayers = @(
    "interfaces/web",
    "interfaces/admin",
    "interfaces/rpc",
    "interfaces/mq",
    "interfaces/job",
    "application/service",
    "application/command",
    "application/query",
    "application/event",
    "domain/model",
    "domain/service",
    "domain/repository",
    "domain/gateway",
    "domain/event",
    "domain/enums",
    "infrastructure/persistence",
    "infrastructure/gateway",
    "infrastructure/mq",
    "infrastructure/cache",
    "infrastructure/converter",
    "config"
)

function New-PackageInfo {
    param([string]$Path, [string]$Description)
    $content = @"
/**
 * $Description
 */
package $(($Path -replace '/', '.'));

/**
 * DDD layer package placeholder.
 */
@SuppressWarnings("unused")
interface PackageInfo {
}
"@
    $filePath = Join-Path $BackendRoot $Path
    $dir = Split-Path $filePath -Parent
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
    Set-Content -Path $filePath -Value $content -Encoding UTF8
}

foreach ($domain in $Domains) {
    $moduleName = "novaplay-module-$($domain.Name)"
    $moduleDir = Join-Path $ModulesRoot $moduleName
    $apiDir = Join-Path $moduleDir "novaplay-module-$($domain.Name)-api"
    $bizDir = Join-Path $moduleDir "novaplay-module-$($domain.Name)-biz"
    $pkg = $domain.Package

    # API module structure
    $apiJava = Join-Path $apiDir "src/main/java/com/novaplay/module/$pkg/api"
    New-Item -ItemType Directory -Path $apiJava -Force | Out-Null
    $apiPkgInfo = @"
/**
 * $($domain.Name) module published API package.
 */
package com.novaplay.module.$pkg.api;

@SuppressWarnings("unused")
interface PackageInfo {
}
"@
    Set-Content -Path (Join-Path $apiJava "package-info.java") -Value $apiPkgInfo -Encoding UTF8

    # BIZ module DDD structure
    foreach ($layer in $DddLayers) {
        $relPath = "novaplay-modules/$moduleName/novaplay-module-$($domain.Name)-biz/src/main/java/com/novaplay/module/$pkg/$layer/package-info.java"
        $layerName = ($layer -split '/')[0]
        New-PackageInfo -Path $relPath -Description "$($domain.Name) module - $layerName layer"
    }
}

Write-Host "Services module scaffold completed."
