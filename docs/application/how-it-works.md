# How the back works

This page explains how the back is built inside: what it contains, how it handles a request, who can call it, where its data is and how it writes its logs.

The back is a Spring Boot application. For now, it only has [health checks](health-checks.md) and [Swagger](swagger.md): no business route and no table exist yet.

## The path of a request

1. Nginx removes `/api` and calls the back on port 8080. See [Integration](../installation/integration.md#nginx-and-the-api-prefix).
2. Spring reads the `X-Forwarded-*` headers, to know the public address of the site.
3. Spring Security checks if the route is public. Otherwise, it requires a login, and answers 401 if it is missing or wrong.
4. The route answers.

## The code

| Place | Role |
|---|---|
| `src/main/java/src/appname/AppnameApplication.java` | Starts the application |
| `src/main/java/src/appname/health` | Paths of the health checks, and their description in Swagger |
| `src/main/java/src/appname/temporarySpringSecurity/SecurityConfig.java` | Who can call what |
| `src/main/resources/application.yaml` | Settings: headers from Nginx, logs and health checks |

`src.appname` is still the name of the template. There is one package per feature.

## Security

| Route | Access |
|---|---|
| `/actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness` | Public |
| Everything else, including Swagger and the routes that don't exist | Login |

- The login uses HTTP Basic: the browser sends the user and the password with each request.
- No user is configured, so Spring Security creates one at each start: `user`, with a new password written in the logs, after `Using generated security password`. This is also true in production.
- This configuration is temporary, as the name of its package says.

To make a route public, add its exact path to `SecurityConfig`.

## Database

The database is H2, in memory, inside the application. It starts empty and is lost at each stop. The [readiness check](health-checks.md) verifies that it answers.

## Logs

The logs go to the console. When `LOGGING_FILE_NAME` is set, they are also saved in that file:

- a new file starts each day, or when the current one reaches 10 MB;
- the old files are compressed, and those of the last 10 days are kept;
- if the file can't be written, the application still starts, with the console only.

`LOGGING_LEVEL_ROOT` chooses the least serious messages to write, in the console and in the file. With an unknown level, the application doesn't start.

The settings are under `logging` in `application.yaml`. In the code, write logs with an SLF4J logger, not with `System.out`: only the logger writes to the file.

To try it, see [Local development](../installation/local-development.md#try-the-logs). To read the logs of the VPS, see [Logs](https://github.com/Radjquit/btg_infra/blob/main/docs/vps/logs.md) in `btg_infra`.
