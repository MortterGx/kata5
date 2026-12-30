#!/usr/bin/env sh
set -eu

BASE_URL="${1:-http://127.0.0.1:8080}"
REQUESTS="${2:-8}"

for route in /api/v1/books /api/v2/books; do
  echo "=== $route ($REQUESTS peticiones) ==="
  i=1
  while [ "$i" -le "$REQUESTS" ]; do
    node=$(curl -sS -D - -o /dev/null "$BASE_URL$route" | tr -d '\r' | awk -F': ' 'tolower($1)=="x-node"{print $2}')
    echo "  #$i -> X-Node: ${node:-(sin X-Node)}"
    i=$((i + 1))
  done
done
