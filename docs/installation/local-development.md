# Local development

This page explains how to run, test and format the back on your computer. The commands are for PowerShell. In Git Bash, or on Linux and macOS, replace `.\mvnw.cmd` with `./mvnw`.

## Requirements

JDK 25 or later (`java.version` in `pom.xml`). The pipeline uses the version written in the `FROM` lines of the `Dockerfile`. Maven isn't needed: `mvnw.cmd` downloads it.

## Run the application

```powershell
.\mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080`. To check it, open `http://localhost:8080/actuator/health`: it must answer `UP`.

The other routes require a login. The user is `user`, and the password is in the console, after `Using generated security password`. It changes at each start.

- To see and try the routes, open [Swagger](../application/swagger.md#open-swagger).
- To use the front with this backend, see [the local development page of `btg_front`](https://github.com/Radjquit/btg_front/blob/main/docs/installation/local-development.md).

## Try the logs

On your computer, the logs only go to the console. To save them in a file too, as in production:

```powershell
$env:LOGGING_FILE_NAME = "$env:TEMP\btg-logs\back.log"
.\mvnw.cmd spring-boot:run
```

The file must contain `Started AppnameApplication`. Stop the application with Ctrl+C, then run `Remove-Item Env:LOGGING_FILE_NAME` to go back to the console only.

To change the level of the messages:

```powershell
$env:LOGGING_LEVEL_ROOT = "debug"
.\mvnw.cmd spring-boot:run
```

The console must contain `DEBUG` lines. Then run `Remove-Item Env:LOGGING_LEVEL_ROOT`.

[How the back works](../application/how-it-works.md#logs) explains what these variables do.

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
