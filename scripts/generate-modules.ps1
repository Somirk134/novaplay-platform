# NovaPlay Full Backend Scaffold Generator
$ErrorActionPreference = "Stop"
$Root = Split-Path $PSScriptRoot -Parent
$BackendRoot = Join-Path $Root "novaplay-services"
$ModulesRoot = Join-Path $BackendRoot "novaplay-modules"

$Domains = @(
    "auth", "user", "game", "companion", "studio", "order", "payment", "wallet",
    "marketing", "social", "governance", "audit", "notification", "search", "operation",
    "customer-service", "risk", "finance", "analytics", "ai", "open-platform", "system"
)

$PackageMap = @{
    "auth" = "auth"
    "user" = "user"
    "game" = "game"
    "companion" = "companion"
    "studio" = "studio"
    "order" = "order"
    "payment" = "payment"
    "wallet" = "wallet"
    "marketing" = "marketing"
    "social" = "social"
    "governance" = "governance"
    "audit" = "audit"
    "notification" = "notification"
    "search" = "search"
    "operation" = "operation"
    "customer-service" = "customerservice"
    "risk" = "risk"
    "finance" = "finance"
    "analytics" = "analytics"
    "ai" = "ai"
    "open-platform" = "openplatform"
    "system" = "system"
}

$DddLayers = @(
    "interfaces/web", "interfaces/admin", "interfaces/rpc", "interfaces/mq", "interfaces/job",
    "application/service", "application/command", "application/query", "application/event",
    "domain/model", "domain/service", "domain/repository", "domain/gateway", "domain/event", "domain/enums",
    "infrastructure/persistence", "infrastructure/gateway", "infrastructure/mq", "infrastructure/cache", "infrastructure/converter",
    "config"
)

function Write-Utf8File($Path, $Content) {
    $dir = Split-Path $Path -Parent
    if ($dir -and -not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
    [System.IO.File]::WriteAllText($Path, $Content, [System.Text.UTF8Encoding]::new($false))
}

# modules parent pom
$moduleArtifacts = ($Domains | ForEach-Object { "        <module>novaplay-module-$_</module>" }) -join "`n"
$modulesParentPom = @"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.novaplay</groupId>
        <artifactId>novaplay-backend</artifactId>
        <version>`${revision}</version>
    </parent>
    <artifactId>novaplay-modules</artifactId>
    <packaging>pom</packaging>
    <name>NovaPlay Modules</name>
    <modules>
$moduleArtifacts
    </modules>
</project>
"@
Write-Utf8File (Join-Path $ModulesRoot "pom.xml") $modulesParentPom

foreach ($domain in $Domains) {
    $pkg = $PackageMap[$domain]
    $moduleDir = Join-Path $ModulesRoot "novaplay-module-$domain"
    $apiArtifact = "novaplay-module-$domain-api"
    $bizArtifact = "novaplay-module-$domain-biz"

    # module parent pom
    $moduleParentPom = @"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.novaplay</groupId>
        <artifactId>novaplay-modules</artifactId>
        <version>`${revision}</version>
    </parent>
    <artifactId>novaplay-module-$domain</artifactId>
    <packaging>pom</packaging>
    <name>NovaPlay Module $domain</name>
    <modules>
        <module>$apiArtifact</module>
        <module>$bizArtifact</module>
    </modules>
</project>
"@
    Write-Utf8File (Join-Path $moduleDir "pom.xml") $moduleParentPom

    # api pom
    $apiPom = @"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.novaplay</groupId>
        <artifactId>novaplay-module-$domain</artifactId>
        <version>`${revision}</version>
    </parent>
    <artifactId>$apiArtifact</artifactId>
    <name>NovaPlay Module $domain API</name>
    <dependencies>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-common</artifactId>
        </dependency>
    </dependencies>
</project>
"@
    Write-Utf8File (Join-Path $moduleDir "$apiArtifact\pom.xml") $apiPom

    # biz pom
    $bizPom = @"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.novaplay</groupId>
        <artifactId>novaplay-module-$domain</artifactId>
        <version>`${revision}</version>
    </parent>
    <artifactId>$bizArtifact</artifactId>
    <name>NovaPlay Module $domain BIZ</name>
    <dependencies>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>$apiArtifact</artifactId>
            <version>`${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-web</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-mybatis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-mq</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
    </dependencies>
</project>
"@
    Write-Utf8File (Join-Path $moduleDir "$bizArtifact\pom.xml") $bizPom

    # api package-info
    $apiPkgInfo = "/**`n * $($domain) module published API.`n */`npackage com.novaplay.module.$pkg.api;`n"
    Write-Utf8File (Join-Path $moduleDir "$apiArtifact\src\main\java\com\novaplay\module\$pkg\api\package-info.java") $apiPkgInfo

    # biz DDD packages
    foreach ($layer in $DddLayers) {
        $layerDesc = ($layer -replace '/', ' - ')
        $bizPkgInfo = "/**`n * $($domain) module DDD layer: $layerDesc`n * Design doc layer name: interface/application/domain/infrastructure`n */`npackage com.novaplay.module.$pkg.$($layer -replace '/', '.');`n"
        $pkgPath = Join-Path $moduleDir "$bizArtifact\src\main\java\com\novaplay\module\$pkg\$($layer -replace '/', '\')\package-info.java"
        Write-Utf8File $pkgPath $bizPkgInfo
    }

    # module spring config
    $configClass = ($pkg.Substring(0,1).ToUpper() + $pkg.Substring(1)) -replace 'service','Service' 
    $configClass = ($domain -split '-' | ForEach-Object { $_.Substring(0,1).ToUpper() + $_.Substring(1) }) -join ''
    $configJava = @"
package com.novaplay.module.$pkg.config;

import org.springframework.context.annotation.Configuration;

/**
 * $domain module Spring configuration.
 */
@Configuration
public class ${configClass}ModuleConfiguration {
}
"@
    Write-Utf8File (Join-Path $moduleDir "$bizArtifact\src\main\java\com\novaplay\module\$pkg\config\${configClass}ModuleConfiguration.java") $configJava

    # spring.factories for module scan
    $imports = "com.novaplay.module.$pkg.config.${configClass}ModuleConfiguration"
    Write-Utf8File (Join-Path $moduleDir "$bizArtifact\src\main\resources\META-INF\spring\org.springframework.boot.autoconfigure.AutoConfiguration.imports") $imports
}

Write-Host "Generated $($Domains.Count) domain modules successfully."
