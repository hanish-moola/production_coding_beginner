# Setup (do this once)

Takes about 30 minutes. When you're done, `./scripts/doctor.sh` should show all green ticks.

## 1. Java 21

The project needs **Java 21** (an LTS, or "long-term support", release). Check what you have with `java -version`.

**macOS / Linux**: use [SDKMAN](https://sdkman.io), which lets you switch Java versions easily:
```bash
curl -s "https://get.sdkman.io" | bash
# open a NEW terminal, then:
sdk install java 21-tem
java -version        # should say 21
```

**Windows**: download the **Temurin 21 (LTS)** `.msi` from [adoptium.net](https://adoptium.net). In the installer, enable **"Set JAVA_HOME variable"** and **"Add to PATH"**. Open a new terminal and check `java -version`.

You do **not** need to install Maven: the `./mvnw` script downloads the right version automatically.

## 2. VS Code

1. Install [VS Code](https://code.visualstudio.com).
2. Open the project folder (**File → Open Folder…**).
3. Click **Install** on the "recommended extensions" pop-up (or open the Extensions panel and search `@recommended`). This installs Java, Spring Boot, Docker, GitLens, and GitHub Pull Requests support.
4. Wait for the Java extension to finish importing ("Java: Ready" in the bottom status bar).

Things to try:
- **Testing** panel (flask icon): run or debug any test with one click.
- **Run and Debug** panel: "Run API" or "Run CLI". Set a breakpoint by clicking left of a line number first.
- `Cmd/Ctrl + click` on any class or method to jump to it.
- `Cmd/Ctrl + Shift + P` → "Java: Clean Java Language Server Workspace" if VS Code ever gets confused.

## 3. Docker

Install [Docker Desktop](https://www.docker.com/products/docker-desktop/) and **open it**. It must be running whenever you work on the project. It runs:
- the development Postgres database (`docker compose up -d`),
- throwaway databases during tests (Testcontainers starts and deletes them for you).

## 4. Git and GitHub

```bash
git --version                      # macOS: prompts to install if missing. Windows: install from git-scm.com
git config --global user.name  "Your Name"
git config --global user.email "you@example.com"   # same email as your GitHub account
```

1. Create a [GitHub](https://github.com) account and send your username to the maintainer. You'll get an email invite to be a collaborator: **accept it**.
2. Install the GitHub CLI: macOS `brew install gh`, Windows `winget install GitHub.cli`, Linux see [cli.github.com](https://cli.github.com).
3. Log in, and let it set up SSH keys for you:
   ```bash
   gh auth login        # choose GitHub.com → SSH → generate a new key → log in with browser
   ```

## 5. Get the code running

```bash
git clone git@github.com:hanish-moola/production_coding_beginner.git
cd production_coding_beginner
cp .env.example .env
./scripts/doctor.sh
docker compose up -d
./mvnw verify
```
The first `./mvnw verify` downloads a lot (Maven, libraries, the Postgres image), so give it a few minutes. You should end with **BUILD SUCCESS** and a line like `Tests run: 21, Failures: 0, Errors: 0, Skipped: 10`. The 10 skipped tests are the bugs waiting for you.

## Troubleshooting

| Symptom | Fix |
|---|---|
| `release version 21 not supported` / `invalid target release` | Maven is using an older Java. Check `java -version` and `echo $JAVA_HOME` in a **new** terminal. |
| VS Code shows red errors everywhere but `./mvnw verify` works | VS Code picked the wrong JDK. `Cmd/Ctrl+Shift+P` → "Java: Configure Java Runtime" → choose 21. Then "Java: Clean Java Language Server Workspace". |
| `Could not find a valid Docker environment` | Docker Desktop isn't running. Open it and wait. |
| `Connection refused` to `localhost:5433` | Run `docker compose up -d`, check with `docker compose ps`. |
| `password authentication failed` | You changed `.env` after the database was created. `docker compose down -v && docker compose up -d` recreates it (and deletes its data). |
| `port is already allocated` | Something else uses port 5433. Change the left-hand number in `docker-compose.yml` and in `DB_URL` in `.env`. |
| `./mvnw: Permission denied` | `chmod +x mvnw transfer.sh scripts/*.sh` |
| `Permission denied (publickey)` on push/clone | Run `gh auth login` again and choose SSH. |
| CI fails on "Check formatting" | Run `./mvnw spotless:apply`, commit, push. |
