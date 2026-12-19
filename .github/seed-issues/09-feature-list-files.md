title: FEATURE: List the files stored in each backend
labels: enhancement
---
## Problem
There's no way to see what's in `db:` or `local:` without opening the database or the folder.

## Proposed behaviour
- `GET /api/files?storage=db` → `[{"name": "hello.txt", "sizeBytes": 37}, ...]`
- `./transfer.sh --list=db`

## Acceptance criteria
- [ ] New method on `StorageBackend`, implemented by both backends
- [ ] Unit test for `LocalFileStorage`, integration test for `PostgresStorage`
- [ ] Documented in the README
