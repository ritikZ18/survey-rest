#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

usage() {
  echo "Usage: ./start.sh [--compose] [--v2]"
  echo "  --compose  Start Postgres + app via docker compose"
  echo "  --v2       Run app with SPRING_PROFILES_ACTIVE=v2 (local)"
}

if [[ "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
  usage
  exit 0
fi

if [[ "${1:-}" == "--compose" ]]; then
  docker compose up --build
  exit 0
fi

if [[ ! -x ./gradlew ]]; then
  chmod +x ./gradlew 2>/dev/null || true
fi

if [[ "${1:-}" == "--v2" ]]; then
  export SPRING_PROFILES_ACTIVE=v2
  export DB_URL=${DB_URL:-jdbc:postgresql://localhost:5432/survey_rest}
  export DB_USER=${DB_USER:-survey_user}
  export DB_PASSWORD=${DB_PASSWORD:-survey_pass}
  export JWT_SECRET=${JWT_SECRET:-change-this-secret-change-this-secret-change-this-secret}
fi

if [[ "${SKIP_BUILD:-0}" == "1" ]]; then
  ./gradlew --no-daemon bootRun
else
  ./gradlew --no-daemon clean build
  ./gradlew --no-daemon bootRun
fi
