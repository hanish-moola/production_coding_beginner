title: BUG-1: local: paths can read and write files outside the storage folder
labels: bug,security,intermediate
---
## What happens
`local:` locations are supposed to be confined to the folder in `transfer.local-root` (`./data` by default). But a path with `..` or an absolute path escapes it:

```bash
./transfer.sh --from=local:../pom.xml --to=db:stolen.txt   # succeeds!
./transfer.sh --from=local:/etc/hosts --to=db:hosts         # succeeds!
```

Anyone who can call the API can read or overwrite any file the app's user can access. In a real company this would be a **security incident**.

## Expected
Both commands fail with `INVALID_LOCATION` (HTTP 400), and nothing is read or written.

## Where to look
`LocalFileStorage.resolve(...)`

## Hints
- `Path.normalize()` collapses `a/../..` segments.
- `Path.startsWith(otherPath)` tells you whether a path sits inside a folder.
- Search the web for "path traversal vulnerability" (OWASP has a good page).

## Done when
- [ ] Remove `@Disabled("BUG-1...")` from `LocalFileStorageTest.refusesPathsOutsideTheRoot` and it passes
- [ ] `./mvnw verify` is green
