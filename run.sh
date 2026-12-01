#!/bin/bash
# Starts the app on http://localhost:8000
#
#   ./run.sh            with the real services, using the keys in .env
#   ./run.sh offline    with the stand-ins: no keys, no internet, no cost
#
# Stop it with Ctrl+C.

if [ -f .env ]; then
  # Load every NAME=value line of .env as an environment variable for this run only.
  # tr strips Windows line endings, which would otherwise end up on the end of each value.
  set -a
  . <(tr -d '\r' < .env)
  set +a
fi

if [ "$1" = "offline" ]; then
  export ACCENTE_OFFLINE=true
fi

./mvnw spring-boot:run
