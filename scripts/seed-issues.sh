#!/usr/bin/env bash
# MAINTAINER ONLY, run once: creates labels and one GitHub issue per file in .github/seed-issues/.
# Each file starts with "title: ..." and "labels: a,b" lines, then "---", then the issue body.
#   ./scripts/seed-issues.sh            # dry run: shows what would be created
#   ./scripts/seed-issues.sh --apply    # actually creates them
set -euo pipefail
cd "$(dirname "$0")/.."

apply=false
[ "${1:-}" = "--apply" ] && apply=true

if $apply; then
  gh label create security     --color B60205 --description "Security problem" --force
  gh label create intermediate --color FBCA04 --description "Needs some Java/Spring knowledge" --force
  gh label create advanced     --color 5319E7 --description "Bigger piece of work" --force
fi

for file in .github/seed-issues/*.md; do
  title=$(sed -n 's/^title: //p' "$file" | head -1)
  labels=$(sed -n 's/^labels: //p' "$file" | head -1)
  body=$(sed '1,/^---$/d' "$file")
  if $apply; then
    gh issue create --title "$title" --label "$labels" --body "$body"
  else
    echo "would create: [$labels] $title"
  fi
done
