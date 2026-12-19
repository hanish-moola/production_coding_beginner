title: BUG-8: SHA-256 checksum is recorded but never verified
labels: bug,intermediate
---
## What happens
Every transfer records a SHA-256 checksum of the source file, but nothing checks that the destination ended up with the same bytes. If storage corrupts or truncates the file, we still report SUCCEEDED, with a checksum that doesn't match what's stored.

## Expected
After writing, read the destination back and compare checksums. If they differ, the transfer fails with `CHECKSUM_MISMATCH`.

## Where to look
`TransferService.transfer(...)` and its `sha256(...)` helper.

## Done when
- [ ] Remove `@Disabled("BUG-8...")` from `TransferServiceTest.corruptedWriteIsDetected` and it passes
- [ ] `./mvnw verify` is green
