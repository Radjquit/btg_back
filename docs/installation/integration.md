# Integration

This page explains what the back expects from what surrounds it: its container, its variables, Nginx and Docker Compose. The values used in production are in [`compose.yaml`](https://github.com/Radjquit/btg_infra/blob/main/compose.yaml) of `btg_infra`.

## The image

| | Value |
|---|---|
| Port | 8080, over HTTP. Only Nginx calls it. |
| User | 10001, without root rights. This user must be able to write in the log folder. |
| Data | None: the database is in memory, and is lost when the container stops |

The user id is written in the `Dockerfile`. Don't change it: the log folder of the VPS belongs to this id. See [File architecture](https://github.com/Radjquit/btg_infra/blob/main/docs/vps/file-architecture.md) in `btg_infra`.

## Variables

Both are optional.

| Variable | Use | Without it |
|---|---|---|
| `LOGGING_FILE_NAME` | File where the logs are saved | The logs only go to the console |
| `LOGGING_LEVEL_ROOT` | Least serious messages to write: `debug`, `info`, `warn` or `error` | `info` |

To change the level in production, see [Logs](https://github.com/Radjquit/btg_infra/blob/main/docs/vps/logs.md#change-the-log-level-for-a-while) in `btg_infra`.

## Nginx and the `/api` prefix

Nginx receives `https://radjquit.com/api/...`, removes `/api` and calls the back: `/api/actuator/health` in the browser is `/actuator/health` here. So never put `/api` in a route.

Nginx sends the public address of the site in the `X-Forwarded-*` headers. The back trusts them and uses them in the addresses it writes, such as those of [Swagger](../application/swagger.md#behind-nginx). It can't check who sent them, so it must only be reachable through Nginx. See [Forwarded headers](https://github.com/Radjquit/btg_infra/blob/main/docs/application/nginx-setup.md#forwarded-headers) in `btg_infra`.

## Health check

Docker Compose calls `/actuator/health/readiness`, inside the container and without a login. Nginx only starts when this check succeeds, and the deployment fails if it doesn't succeed in time. [Health checks](../application/health-checks.md) explains what it verifies.
