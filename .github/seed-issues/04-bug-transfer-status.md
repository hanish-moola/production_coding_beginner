title: BUG-4: Failed transfers show up as SUCCEEDED (or stuck IN_PROGRESS) in the audit log
labels: bug,intermediate
---
## What happens
`GET /api/transfers` is our audit trail. But:

- If writing to the destination fails (disk full, database down), the transfer is still recorded as **SUCCEEDED**, because the status is saved *before* the write happens.
- If the source doesn't exist, the row stays **IN_PROGRESS** forever.

Support staff trust this log. Right now it lies to them.

## Expected
- A transfer is marked SUCCEEDED only after the file has been written.
- Any failure updates the row to FAILED, with the error message in `error`.
- The caller still gets the error (don't swallow it).

## Where to look
`TransferService.transfer(...)`; see `Transfer.failed(...)`, which exists but nothing calls it.

## Done when
- [ ] Remove `@Disabled("BUG-4...")` from `TransferServiceTest.failedWriteIsRecordedAsFailed` and it passes
- [ ] `./mvnw verify` is green
