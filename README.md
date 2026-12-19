# production_coding_beginner

A small but **real-shaped** Java service for learning how production code is built, tested, and changed as a team, using VS Code, Docker, and GitHub.

The app is a **file transfer system**: it moves small files between a folder on your machine (`local:`) and a Postgres database (`db:`), records every attempt in an audit log, and can be driven from the command line or a REST API.

It works, but **it has bugs on purpose.** Each one is a GitHub Issue written like a real ticket, with a test waiting to prove your fix. Fix them, then make the project your own.

## Quick start

First time? Follow **[docs/SETUP.md](docs/SETUP.md)** to install Java 21, VS Code, Docker, and the GitHub CLI. Then:

```bash
git clone git@github.com:hanish-moola/production_coding_beginner.git
cd production_coding_beginner
cp .env.example .env            # local settings (git ignores this file)
./scripts/doctor.sh             # checks your machine is ready
docker compose up -d            # starts Postgres in Docker
./mvnw verify                   # builds and runs every test: expect BUILD SUCCESS
./transfer.sh --from=local:inbox/hello.txt --to=db:hello.txt
```

> Windows: use **Git Bash** for these commands (it comes with Git for Windows), or WSL.

## Using it

**Command line**
```bash
./transfer.sh --from=local:inbox/hello.txt --to=db:hello.txt
./transfer.sh --from=db:hello.txt --to=local:outbox/hello.txt
./transfer.sh --from=local:inbox/hello.txt --to=db:hello.txt --overwrite
```
`local:` paths are relative to the `data/` folder. `db:` names are rows in the `stored_files` table.

**REST API**: start it with `./mvnw spring-boot:run` (or **Run API** in VS Code's Run and Debug panel), then:
```bash
curl -X POST localhost:8080/api/transfers -H 'Content-Type: application/json' \
     -d '{"from": "local:inbox/hello.txt", "to": "db:hello.txt", "overwrite": true}'
curl localhost:8080/api/transfers          # latest 50 transfers
curl localhost:8080/api/transfers/1        # one transfer
curl localhost:8080/actuator/health        # is the app up?
```

## Everyday commands

| Command | What it does |
|---|---|
| `./mvnw verify` | Format code, compile, run all tests. Run before every push. |
| `./mvnw test -Dtest=LocalFileStorageTest` | Run one test class |
| `./mvnw spring-boot:run` | Start the REST API on port 8080 |
| `docker compose up -d` / `down` | Start / stop Postgres (`down -v` also deletes its data) |
| `docker compose exec postgres psql -U filetransfer filetransfer` | Open a SQL prompt (`\dt` lists tables, `\q` quits) |

## Where to go next

1. **[docs/SETUP.md](docs/SETUP.md)**: install everything (once).
2. **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)**: how the code is organised and why.
3. **[CONTRIBUTING.md](CONTRIBUTING.md)**: the git workflow, branch names, and a walkthrough of your first PR.
4. **[Issues](../../issues)**: pick a `good first issue`, then `intermediate`, then `enhancement`.
