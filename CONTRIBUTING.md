# Contributing: how we work

This repo works like a real team's: **issues → branches → pull requests → review.** One difference: **pull requests here are never merged.** `main` always stays the starter code so everyone begins from the same place. Your branch and PR are your work. The review is the point.

`main` is protected: you can't push to it, and you don't need to.

## The loop

```bash
# 1. Start from the latest main
git switch main
git pull

# 2. Create a branch for ONE issue
git switch -c bugfix/8-hardcoded-credentials-alex

# 3. Code, test, repeat
./mvnw verify

# 4. Commit in small steps
git add -p                       # review each change before staging it
git commit -m "fix: read database password from environment (#8)"

# 5. Push and open a PR
git push -u origin HEAD
gh pr create --fill              # or use the link git prints / VS Code's GitHub panel

# 6. Respond to review: commit more and push again; the PR updates itself
```

## Branch names

Use the GitHub **issue number** (the `#8` in the URL), not the `BUG-n` label. For example, BUG-7 is issue #8.

```
<type>/<issue-number>-<short-description>-<your-name>
```

| Type | Use for | Example |
|---|---|---|
| `bugfix/` | Fixing something broken | `bugfix/2-path-traversal-sam` |
| `feature/` | Something new | `feature/11-delete-endpoint-priya` |
| `chore/` | Build, dependencies, tooling | `chore/upgrade-spring-boot-sam` |
| `docs/` | Documentation only | `docs/clarify-windows-setup-priya` |
| `test/` | Only adding/improving tests | `test/more-postgres-cases-sam` |

Rules: lowercase, words joined with `-`, no spaces, include the issue number, **your name at the end** (several people fix the same issue, so names keep branches unique). One branch = one issue.

## Commit messages

We use [Conventional Commits](https://www.conventionalcommits.org):

```
<type>: <what changed, imperative mood, lowercase> (#<issue>)
```
```
fix: reject paths outside the storage root (#2)
test: cover exactly-at-limit file size (#4)
feat: add DELETE /api/files endpoint (#11)
refactor: move size check into TransferService (#4)
docs: explain Testcontainers in ARCHITECTURE.md
```

Write "add", not "added" or "adds". Imagine "this commit will…" in front of it. Small commits beat one giant "fixed stuff" commit.

## Pull requests

- Title: like a commit message, e.g. `fix: reject paths outside the storage root (#2)`.
- Fill in the template. `Closes #2` links the PR to the issue.
- **CI must be green.** If it's red, click **Details**, read the failure, fix, and push.
- Keep it focused: one issue per PR. If you spot something else, open a new issue.
- Reviewers comment on lines. Reply to each comment, push a fix, then click **Resolve conversation**.

## Keeping your branch up to date

If `main` changes while you're working:

```bash
git fetch origin
git rebase origin/main          # replays your commits on top of the new main
# if there are conflicts: edit the files (VS Code shows "Accept Current / Incoming / Both"),
#   git add <file>
#   git rebase --continue
git push --force-with-lease     # needed after a rebase; safe: refuses if someone else pushed
```

Only force-push **your own** branches. Never anyone else's, and never `main`.

## Your first PR: a walkthrough (BUG-7)

1. Open issue **#8, "BUG-7: Database password is hard-coded"**, and assign it to yourself.
2. `git switch main && git pull && git switch -c bugfix/8-hardcoded-credentials-<you>`
3. Open `src/test/java/com/example/filetransfer/ConfigHygieneTest.java`. Delete the `@Disabled(...)` line.
4. Run the test with the ▶ next to it in VS Code (or `./mvnw test -Dtest=ConfigHygieneTest`). It **fails**. Good: now you've proven the bug exists.
5. Fix `src/main/resources/application.yml` as the issue describes.
6. Run the test again: **green**. Then the full `./mvnw verify`.
7. Check it end to end: change the password in `.env`, `docker compose down -v && docker compose up -d`, `./transfer.sh --from=local:inbox/hello.txt --to=db:hello.txt`.
8. `git status` (make sure `.env` is **not** listed!), then `git add -p`, `git commit -m "fix: read database credentials from environment (#8)"`.
9. `git push -u origin HEAD` and `gh pr create --fill`. Fill in the template.
10. Watch CI go green, then wait for review.

That's the whole job, at every company: understand the ticket, prove the bug with a test, fix it, verify, explain it in a PR.

## Making it your own

Once you've done a few bugs, the `enhancement` issues are open-ended. Or start your own: copy the repo to your own GitHub account (**Use this template** or a fork), and there **you** own `main` and merge your own PRs, which is the real-world flow.
