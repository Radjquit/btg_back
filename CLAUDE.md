# btg_back

The BTG API: Spring Boot 4, Java, Maven, with an H2 database.

The shared rules and the workflow are in `btg_shared/CLAUDE.md`, next to this repository. Read the `back` skill (`.claude/skills/back/SKILL.md`) before changing the application.

## Commands

These are for PowerShell. In Git Bash, or on Linux and macOS, replace `.\mvnw.cmd` with `./mvnw`.

| Command | Use |
|---|---|
| `.\mvnw.cmd spring-boot:run` | Run the API on http://localhost:8080 |
| `.\mvnw.cmd test` | Unit tests |
| `.\mvnw.cmd spotless:apply` | Format the code. Run it before every commit. |

The pipeline runs the tests and `spotless:check`.

## Structure

- `src/main/java/src/appname`: the application. `src.appname` is still the name of the template.
- `temporarySpringSecurity/SecurityConfig.java`: who can call what. It is temporary, with HTTP Basic.
- `src/main/resources/application.yaml`: configuration, including the health checks.

Nginx removes the `/api` prefix before it calls the back: `/api/users` in the browser is `/users` here. Never put `/api` in a route.
