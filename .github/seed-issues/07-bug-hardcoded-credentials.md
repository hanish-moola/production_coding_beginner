title: BUG-7: Database password is hard-coded in application.yml
labels: bug,security,good first issue
---
## What happens
`src/main/resources/application.yml` contains the database URL, username and **password** in plain text. Anything committed to git is effectively public forever (it stays in history even after you delete it).

It also means the `.env` file is ignored: change `DB_PASSWORD` in `.env`, recreate the database (`docker compose down -v && docker compose up -d`), and the app can no longer connect.

## Expected
`application.yml` reads all three values from environment variables (`DB_URL`, `DB_USER`, `DB_PASSWORD`), which come from your local `.env` file. The password must have **no default value** in the file.

## Where to look
`src/main/resources/application.yml`. The `spring.config.import` line already loads `.env`.

## Hints
Spring syntax for "use an environment variable": `${NAME}`. With a fallback: `${NAME:fallback}` (fine for the URL and username, not for the password).

## Done when
- [ ] Remove `@Disabled("BUG-7...")` from `ConfigHygieneTest` and it passes
- [ ] Change the password in `.env`, run `docker compose down -v && docker compose up -d`, and `./transfer.sh --from=local:inbox/hello.txt --to=db:hello.txt` still works
