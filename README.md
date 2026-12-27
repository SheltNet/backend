# SheltNet Backend

SheltNet Backend is the Kotlin service behind SheltNet. It manages users, invitations, subscriptions, and service nodes, and delivers events over WebSocket. The backend has run as part of a live SheltNet deployment.

The service uses Ktor on Java 21 and Exposed for database access. The Docker Compose setup runs PostgreSQL 17 alongside the backend. The application also supports SQLite and an in-memory database for standalone use.

## Run locally

Install Docker with the Compose plugin, then copy the example configuration.

```sh
cp .env.example .env
```

Set `POSTGRES_PASSWORD`, `API_KEY`, and `NODE_BEARER` in `.env` before starting. Replace the example values with distinct secrets. Keep `.env` local.

```sh
docker compose up -d --build
curl -fsS http://127.0.0.1:8080/api/v1/health
```

The versioned API starts at `/api/v1`. Protected routes expect an `Authorization: Bearer <token>` header. The health endpoint checks the database and returns `{"ok":true}` when the check passes.

| Variable | Purpose |
| --- | --- |
| `BIND_ADDRESS` | Host address for the published port. Defaults to `127.0.0.1`. |
| `PORT` | Published host port. Defaults to `8080`. The container listens on `8080`. |
| `IMAGE` | Backend image name. Defaults to `shelt-backend:local`. |
| `LOG_LEVEL` | Application log level. Defaults to `INFO`. |

Compose stores configuration under `backend/config/` and persistent data under `backend/data/`. See [.env.example](.env.example) for the other settings.

### Run a published image

If your account can pull the GHCR package, set `IMAGE=ghcr.io/sheltnet/backend:master` in `.env`, then run:

```sh
docker compose up -d --no-build --pull always
```

## Build and test

With JDK 21, use the Gradle wrapper:

```sh
./gradlew test
./gradlew buildFatJar
```

The executable JAR is written to `build/libs/app.jar`. Gitea Actions and GitHub Actions provide separate manual workflows for running tests and publishing Docker images. Gitea is the primary repository. GitHub hosts the mirror.

## License

SheltNet Backend is source-available under the [SheltNet Personal Use License 1.0](LICENSE). Personal, noncommercial self-hosting for yourself, your family, and friends you personally know is permitted. Commercial use, public hosting, and redistribution require separate written permission, subject to the platform rights described in the license.
