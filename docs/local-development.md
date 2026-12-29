# Local development

This page explains how to run, test and format the back on your computer. The commands are for PowerShell. In Git Bash, or on Linux and macOS, replace `.\mvnw.cmd` with `./mvnw`.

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

For the production address and login, see [the installation page of `btg_infra`](https://github.com/Radjquit/btg_infra/blob/main/docs/INSTALL.md#open-swagger-in-production).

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
