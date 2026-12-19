title: BUG-3: File size limit is off by one and skipped for db: sources
labels: bug,intermediate
---
## What happens
`transfer.max-file-size` (5MB) is meant to be the largest file we accept. Two problems:

1. A file of **exactly** 5MB is rejected, so the limit is really "less than 5MB".
2. The check only happens when reading `local:` files. Anything read from `db:` (or any future storage) skips it entirely, so a huge row can be copied to disk.

## Expected
- A file of exactly the limit transfers; one byte more is rejected with `TOO_LARGE` (HTTP 413).
- The rule applies whatever the source is.

## Where to look
`LocalFileStorage.read(...)` and `TransferService.transfer(...)`. Ask yourself which class *owns* this business rule.

## Done when
- [ ] Remove both `@Disabled("BUG-3...")` lines in `TransferServiceTest` and they pass
- [ ] `./mvnw verify` is green
