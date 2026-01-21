#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

if [[ ! -x ./gradlew ]]; then
  chmod +x ./gradlew 2>/dev/null || true
fi

if [[ "${SKIP_BUILD:-0}" == "1" ]]; then
  ./gradlew --no-daemon bootRun
else
  ./gradlew --no-daemon clean build
  ./gradlew --no-daemon bootRun
fi
