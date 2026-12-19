# Architecture

## The flow of one transfer

```
  ./transfer.sh                    POST /api/transfers
        │                                  │
   cli/TransferCli                  api/TransferController ── api/GlobalExceptionHandler
        └──────────────┬───────────────────┘                   (errors → HTTP status)
                       ▼
             service/TransferService          ← business rules: size limit, overwrite,
                       │                         checksum, audit log
          ┌────────────┼──────────────┐
          ▼            ▼              ▼
 storage/LocalFileStorage   storage/PostgresStorage   domain/TransferRepository
     (data/ folder)         (stored_files table)       (transfers table)
```

## Packages: one job each

| Package | Job | Knows about HTTP? | Knows about SQL? |
|---|---|---|---|
| `api` | Turn HTTP requests into service calls, results into JSON | yes | no |
| `cli` | Turn command-line arguments into service calls | no | no |
| `service` | The rules of a transfer. The heart of the app. | no | no |
| `storage` | Read/write bytes in one specific place | no | only `PostgresStorage` |
| `domain` | The `Transfer` record and its repository (the audit log) | no | via Spring Data |
| `config` | Typed settings from `application.yml` | no | no |

Why split it like this? Because the CLI and the API share **all** the logic in `TransferService`, and you can test that logic in milliseconds without a web server or a database (see `TransferServiceTest`).

## Key ideas you'll meet

- **Dependency injection.** Classes ask for what they need in their constructor (`TransferService(List<StorageBackend> backends, ...)`), and Spring builds and passes them in. Tests pass in fakes instead.
- **An interface with several implementations.** `StorageBackend` is implemented by `LocalFileStorage` and `PostgresStorage`. `TransferService` never knows which one it's talking to: it picks by the scheme (`local`, `db`). Adding S3 means adding a class, not editing the service.
- **Database migrations.** The schema lives in `src/main/resources/db/migration/V1__init.sql`. Flyway runs it on startup. To change the schema, add `V2__describe_change.sql`; never edit a migration that has already run.
- **Configuration outside code.** `application.yml` holds settings; secrets come from environment variables / `.env` (see BUG-7). `application-cli.yml` overrides settings when the `cli` profile is active.
- **Records.** `Transfer`, `TransferRequest`, `TransferResponse` are Java `record`s: immutable data classes. "Changing" one means making a new copy (`transfer.failed(...)`).
- **Separate API and database shapes.** `TransferResponse` (what clients see) is separate from `Transfer` (what's stored), so either can change without breaking the other.

## Tests

| Kind | Example | Needs Docker? | Speed |
|---|---|---|---|
| Unit | `LocalFileStorageTest`, `TransferServiceTest` | no | milliseconds |
| Integration | `PostgresStorageIntegrationTest`, `TransferApiIntegrationTest` | yes (Testcontainers) | seconds |

Integration tests never touch your `docker compose` database. Testcontainers starts a fresh Postgres for the test run and deletes it afterwards.

## Where to add things

| I want to… | Touch |
|---|---|
| Add a REST endpoint | `api/` (+ a method in `service/` if it has rules) |
| Add a new storage type | new class in `storage/` implementing `StorageBackend` |
| Add a DB column/table | new `V<n>__*.sql` migration, then the record in `domain/` |
| Add a setting | `TransferProperties` + `application.yml` |
