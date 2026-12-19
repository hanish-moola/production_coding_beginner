title: FEATURE: Delete a stored file
labels: enhancement
---
## Problem
Files can be created but never removed.

## Proposed behaviour
`DELETE /api/files/db:hello.txt` → `204`, or `404` if it doesn't exist. Every deletion is recorded in the audit log.

## Acceptance criteria
- [ ] Works for `local:` and `db:`
- [ ] Respects the same path rules as transfers (see BUG-1)
- [ ] Tests for success and not-found
