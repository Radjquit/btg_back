# Health checks

This page explains the health checks of the back: what each one verifies, who can call it and what it answers.

| Route | Question | What it verifies | Access |
|---|---|---|---|
| `/actuator/health` | Is the application healthy? | All the checks of Spring Boot, including the database | Public |
| `/actuator/health/liveness` | Is the application running? | The application itself, not the database | Public |
| `/actuator/health/readiness` | Can the application answer requests? | The application and the database | Public |
| `/actuator/health/readiness-details` | Same as readiness, with the state of each component | The application and the database | Login |

On the site, add `/api` at the start: `https://radjquit.com/api/actuator/health`.

## Answers

| Status | Meaning |
|---|---|
| 200 | `UP`: everything that the route verifies works |
| 503 | `DOWN` or out of service: something doesn't work |
| 401 | Only for `readiness-details`: the login is missing or wrong |

The public routes only return the status, for example `{"status":"UP"}`. `/actuator/health` also lists the names of the other checks. The cause of a problem is only in `readiness-details`, because it can contain internal information.

When the database doesn't answer, readiness is `DOWN` but liveness stays `UP`: restarting the application wouldn't repair the database.

## Who uses them

- Docker Compose calls readiness to know if the back is healthy. See [Integration](../installation/integration.md#health-check).
- The home page of the front has a button for each of the four routes.

## Where they are configured

- `application.yaml`, under `management`: what each route verifies and shows. The other Actuator routes, such as `/actuator/env`, aren't available.
- `HealthPaths.java`: the paths.
- `SecurityConfig.java`: which ones are public.
- `HealthOpenApiConfig.java`: their description in Swagger. Spring Boot serves them through one generic route, which Swagger can't list by itself.

If you add or rename a route, change these four places.
