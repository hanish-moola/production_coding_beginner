title: FEATURE: Add an S3-compatible storage backend (MinIO)
labels: enhancement,advanced
---
## Problem
Real systems move files to object storage like Amazon S3.

## Proposed behaviour
A new `s3:` scheme backed by MinIO running in `docker-compose.yml`, e.g. `./transfer.sh --from=db:hello.txt --to=s3:bucket/hello.txt`.

## Acceptance criteria
- [ ] New `StorageBackend` implementation; **no changes** needed in `TransferService` (that's the point of the interface)
- [ ] MinIO service added to `docker-compose.yml`, credentials in `.env.example`
- [ ] Integration test using Testcontainers' MinIO module
- [ ] `docs/ARCHITECTURE.md` updated
