title: BUG-2: Reading local files leaks file handles
labels: bug,good first issue
---
## What happens
Every `local:` read opens a file and never closes it. Under load the operating system runs out of file handles and **every** transfer starts failing with `Too many open files` until the app is restarted. (On Windows, leaked handles also stop you deleting the file.)

A side effect: reading a missing file throws `FileNotFoundException` instead of the `NoSuchFileException` that `StorageBackend` promises.

## Expected
Files are closed as soon as they've been read, even if reading throws an error.

## Where to look
`LocalFileStorage.read(...)`

## Hints
- Look up Java's **try-with-resources** statement.
- Or check whether `java.nio.file.Files` already has a one-line method that opens, reads, and closes for you.

## Done when
- [ ] Remove both `@Disabled("BUG-2...")` lines in `LocalFileStorageTest` and they pass
- [ ] `./mvnw verify` is green
