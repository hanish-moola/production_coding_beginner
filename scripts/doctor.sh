#!/usr/bin/env bash
# Checks that this machine is ready to work on the project. Safe to run any time.
#   ./scripts/doctor.sh
cd "$(dirname "$0")/.."
problems=0
ok()   { printf '  \033[32m✓\033[0m %s\n' "$1"; }
fail() { printf '  \033[31m✗\033[0m %s\n      → %s\n' "$1" "$2"; problems=$((problems + 1)); }

echo "Checking your setup..."

java_bin="${JAVA_HOME:+$JAVA_HOME/bin/}java"
if ! command -v "$java_bin" >/dev/null 2>&1; then
  fail "Java not found" "Install Java 21: see docs/SETUP.md#1-java-21"
else
  major=$("$java_bin" -version 2>&1 | head -1 | sed -E 's/.*version "([0-9]+).*/\1/')
  if [ "$major" -ge 21 ] 2>/dev/null; then ok "Java $major"
  else fail "Java $major found, need 21 or newer" "See docs/SETUP.md#1-java-21 (then open a new terminal)"; fi
fi

command -v git >/dev/null 2>&1 && ok "git $(git --version | awk '{print $3}')" \
  || fail "git not found" "See docs/SETUP.md#4-git-and-github"

if ! command -v docker >/dev/null 2>&1; then
  fail "Docker not found" "Install Docker Desktop: see docs/SETUP.md#3-docker"
elif ! docker info >/dev/null 2>&1; then
  fail "Docker is installed but not running" "Open the Docker Desktop app and wait for it to say 'running'"
else
  ok "Docker is running"
fi

if command -v gh >/dev/null 2>&1; then
  gh auth status >/dev/null 2>&1 && ok "GitHub CLI logged in" \
    || fail "GitHub CLI not logged in" "Run: gh auth login"
else
  fail "GitHub CLI (gh) not found" "See docs/SETUP.md#4-git-and-github"
fi

[ -f .env ] && ok ".env file exists" || fail ".env file missing" "Run: cp .env.example .env"

if [ "$problems" -eq 0 ]; then
  echo "All good! Next: docker compose up -d && ./mvnw verify"
else
  echo "$problems problem(s) found. Fix them and run this again."
  exit 1
fi
