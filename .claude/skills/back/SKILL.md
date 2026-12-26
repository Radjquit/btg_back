---
name: back
description: Conventions for the BeeTeaGether back (Spring Boot, Java) - structure, security, health checks, configuration and tests. Use when creating or changing Java code or configuration in btg_back.
---

# Work on the back

The application is still small. Don't add layers, base classes or a dependency before the ticket needs them.

## Structure

- One package per feature, with its controller, service and repository together.
- A controller only reads the request and returns the response. Business rules go in a service, once there are some.
- Use a `record` for requests and responses. Never return a JPA entity.
- Use constructor injection in the application. `@Autowired` on a field is for tests only.
- Validate what comes from outside, and answer with the right HTTP status. Never return a stack trace or an internal message.
- No `/api` in the routes: Nginx removes it.

## Security

- Every route requires a login, unless `SecurityConfig` says otherwise. When a route must be public, add its exact path, not a wide pattern, and say it in the specification.
- Write a test for the access without a login, and with a wrong one.
- Never write a password, a token or a key in the code, the configuration or the logs. Use an environment variable.

## Health checks

- `/actuator/health`, `/liveness` and `/readiness` are public and only return the status. `/readiness-details` requires a login.
- Docker Compose uses the readiness check to know if the back is healthy. If it fails, the deployment fails: ask before changing it.
- No other Actuator endpoint is exposed. `HealthProbesTest` checks it.

## Tests

- JUnit, with `MockMvc` for the routes. Look at `HealthProbesTest` first.
- Name a test `subject_condition_result`, for example `readinessDetails_wrongPassword_isRejected`.
- Test through the route when you can, including the errors.
- Use `@SpringBootTest` only when the test needs the whole application. Use a smaller slice, such as `@WebMvcTest`, otherwise.
- If a test breaks the application context, such as closing the database, add `@DirtiesContext`.
