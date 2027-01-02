# Swagger

This page explains how to open Swagger, which lists the routes of the back and lets you try them, and how it works behind Nginx.

## Open Swagger

| Where | Address |
|---|---|
| Your computer, with the application running | `http://localhost:8080/swagger-ui/index.html` |
| Production | See [Swagger in production](https://github.com/Radjquit/btg_infra/blob/main/docs/application/swagger.md) in `btg_infra` |

It requires a login: the user is `user`, and the password is [in the logs](how-it-works.md#security).

## What it shows

springdoc reads the controllers and describes their routes, with nothing to write. It can't see the health checks, so `HealthOpenApiConfig.java` adds them.

The description alone, in JSON, is on `/v3/api-docs`.

## Behind Nginx

In production, Nginx removes `/api` before it calls the back. The back adds it again to the addresses in its answers, so that the next call of the browser goes through Nginx to the back, and not to the front.

The `server.request.header.forwarded` settings in `application.yaml` do this, with the headers that Nginx sends: see [Forwarded headers](https://github.com/Radjquit/btg_infra/blob/main/docs/application/nginx-setup.md#forwarded-headers) in `btg_infra`.
