$ErrorActionPreference = "Stop"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$Root = Split-Path $PSScriptRoot -Parent
Set-Location (Join-Path $Root "backend")
mvn clean package -DskipTests @args
