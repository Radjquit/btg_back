# Local development

This page explains how to run, test and format the back on your computer, and where its logs go. The commands are for PowerShell. In Git Bash, or on Linux and macOS, replace `.\mvnw.cmd` with `./mvnw`.

## Requirements

JDK 25 or later (`java.version` in `pom.xml`). The pipeline uses the version written in the `FROM` lines of the `Dockerfile`. Maven isn't needed: `mvnw.cmd` downloads it.

## Run the application

```powershell
.\mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080`. To check it, open `http://localhost:8080/actuator/health`: it must answer `UP`.

The other routes require a login. The user is `user`, and Spring Security prints a new password in the console at each start (`Using generated security password`).

The data is in an H2 database in memory: it is lost when the application stops.

To use the front with this backend, see [the local development page of `btg_front`](https://github.com/Radjquit/btg_front/blob/main/docs/local-development.md).

## Swagger

With the application running, open `http://localhost:8080/swagger-ui/index.html` to see and try the routes of the API. Use the login described above.

In production, Nginx removes `/api` before it calls the back. The back adds it again to the addresses in its answers, so that the next call of the browser goes through Nginx to the back, and not to the front. The `server.request.header.forwarded` settings in `application.yaml` do this, with the headers that Nginx sends: see [Forwarded headers](https://github.com/Radjquit/btg_infra/blob/main/docs/FORWARDED-HEADERS.md) in `btg_infra`.

For the production address, see [the installation page of `btg_infra`](https://github.com/Radjquit/btg_infra/blob/main/docs/INSTALL.md#open-swagger-in-production).

## Logs

The logs go to the console. When the `LOGGING_FILE_NAME` variable is set, as in production, they are also saved in that file, with a new file each day. This variable is defined in docker compose file.
The files of the last 10 days are kept, compressed. The settings are under `logging` in `application.yaml`.

In the code, write logs with an SLF4J logger, not with `System.out`: only the logger writes to the file.

To try it:

```powershell
$env:LOGGING_FILE_NAME = "$env:TEMP\btg-logs\back.log"
.\mvnw.cmd spring-boot:run
```

The file must contain `Started AppnameApplication`. Stop the application with Ctrl+C, then run `Remove-Item Env:LOGGING_FILE_NAME` to go back to the console only.

The `LOGGING_LEVEL_ROOT` variable chooses the least serious messages to write, in the console and in the file: `debug`, `info` (the default), `warn` or `error`. To try it:

```powershell
$env:LOGGING_LEVEL_ROOT = "debug"
.\mvnw.cmd spring-boot:run
```

The console must contain `DEBUG` lines. Then run `Remove-Item Env:LOGGING_LEVEL_ROOT`.

- With an unknown level, the application doesn't start.
- With `error`, the password that Spring generates isn't written, so nobody can log in.

To read the logs of the VPS, see [the installation page of `btg_infra`](https://github.com/Radjquit/btg_infra/blob/main/docs/INSTALL.md#15-back-and-front-logs).

## Test

```powershell
.\mvnw.cmd test
```

The coverage report is in `target/site/jacoco/index.html`.

## Format

```powershell
.\mvnw.cmd spotless:apply
```

The pipeline fails if a file isn't formatted. Run it before each commit.
