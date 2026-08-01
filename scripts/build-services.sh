#!/usr/bin/env bash
set -euo pipefail
ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21}"
cd "$ROOT_DIR/novaplay-services"
mvn clean package -DskipTests "$@"
