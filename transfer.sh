#!/usr/bin/env bash
# Run one transfer from the command line.
#   ./transfer.sh --from=local:inbox/hello.txt --to=db:hello.txt
#   ./transfer.sh --from=db:hello.txt --to=local:outbox/hello.txt --overwrite
# Exit code: 0 = success, 1 = transfer failed, 2 = bad arguments.
set -euo pipefail
cd "$(dirname "$0")"
./mvnw -q -DskipTests package
exec "${JAVA_HOME:+$JAVA_HOME/bin/}java" -jar target/file-transfer-0.1.0-SNAPSHOT.jar --spring.profiles.active=cli "$@"
