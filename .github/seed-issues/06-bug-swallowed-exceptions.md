title: BUG-6: API returns 200 OK with an empty body when a transfer fails
labels: bug,good first issue
---
## What happens
```bash
curl -i -X POST localhost:8080/api/transfers \
  -H 'Content-Type: application/json' \
  -d '{"from":"local:does-not-exist.txt","to":"db:x.txt"}'
```
returns `HTTP/1.1 200` with no body. A stack trace is printed to the console via `e.printStackTrace()`, which doesn't go through our logging and is invisible in production log tools.

Clients think the transfer worked.

## Expected
An error status with a JSON explanation, e.g. `404` with `{"reason": "NOT_FOUND", "detail": "Not found: local:does-not-exist.txt", ...}`.

## Where to look
`TransferController.create(...)`. Then read `GlobalExceptionHandler`: it already knows how to turn errors into proper responses, if the controller lets them through.

## Done when
- [ ] Remove `@Disabled("BUG-6...")` from `TransferApiIntegrationTest.failedTransferReturnsAnErrorStatus` and it passes
- [ ] `./mvnw verify` is green
