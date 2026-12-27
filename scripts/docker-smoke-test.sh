#!/usr/bin/env bash
set -euo pipefail

IMAGE="${SMOKE_IMAGE:-shelt-backend:smoke}"
TOKEN="smoke-test-token"

CONTAINER=$(docker run -d \
    --network none \
    -e DATABASE_TYPE=MEMORY \
    -e API_KEY="$TOKEN" \
    -e NODE_BEARER="$TOKEN" \
    -e MAIN_BOT_USERNAME=smoke_test_bot \
    "$IMAGE")

cleanup() {
    docker rm -f "$CONTAINER" >/dev/null 2>&1 || true
}

trap cleanup EXIT

READY=false

for ((i = 0; i < 40; i++)); do
    if docker exec "$CONTAINER" \
        wget -q -O /dev/null \
        http://127.0.0.1:8080/api/v1/health
    then
        READY=true
        break
    fi

    sleep 1
done

if [ "$READY" != true ]; then
    docker logs "$CONTAINER"
    exit 1
fi

echo "Health check passed"

URL="http://127.0.0.1:8080/api/v1/db"

assert_unauthorized() {
    local output

    output=$(docker exec "$CONTAINER" \
        wget -S -O /dev/null "$@" "$URL" 2>&1 || true)

    if ! grep -Eq 'HTTP/1\.[01] 401' <<< "$output"; then
        echo "$output"
        exit 1
    fi
}

assert_unauthorized
assert_unauthorized --header="Authorization: Bearer ${TOKEN}-invalid"

echo "Unauthorized API checks passed"

docker exec "$CONTAINER" \
    wget -q -O /dev/null \
    --header="Authorization: Bearer $TOKEN" \
    "$URL"

echo "Authenticated API check passed"
echo "Docker smoke test passed"
