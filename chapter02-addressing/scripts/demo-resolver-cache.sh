#!/usr/bin/env bash
# Runs ResolverCache with TTL 30 and TTL 0 in separate JVMs (Listing ch2-cache-output).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
CP="$ROOT/chapter02-addressing/build/classes/java/main:$ROOT/chapter02-addressing/build/resources/main"

"$ROOT/gradlew" -p "$ROOT" :chapter02-addressing:classes -q

echo "=== TTL 30 seconds ==="
java -cp "$CP" com.net.ch2.ResolverCache 30

echo
echo "=== TTL 0 seconds ==="
java -cp "$CP" com.net.ch2.ResolverCache 0
