title: BUG-5: Transfers silently overwrite existing files
labels: bug,good first issue
---
## What happens
```bash
./transfer.sh --from=local:inbox/hello.txt --to=db:report.txt
./transfer.sh --from=local:inbox/other.txt --to=db:report.txt   # old report.txt is gone, no warning
```
The API and CLI both accept an `overwrite` flag (`"overwrite": true` / `--overwrite`), but it's ignored: files are always replaced.

## Expected
- Without the flag, if the destination exists → fail with `ALREADY_EXISTS` (HTTP 409) and leave it untouched.
- With the flag → replace it.

## Where to look
`TransferService.transfer(...)`. Notice the `overwrite` parameter is never used (VS Code greys it out). `StorageBackend.exists(...)` will help.

## Done when
- [ ] Remove `@Disabled("BUG-5...")` from `TransferServiceTest.existingDestinationIsNotOverwrittenByDefault` and it passes
- [ ] `./mvnw verify` is green
