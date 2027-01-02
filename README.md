# btg_back

The BTG API, built with Spring Boot.

## Documentation

### Installation and integration

| Page | Content |
|---|---|
| [Local development](docs/installation/local-development.md) | Run, test and format the back on your computer |
| [Integration](docs/installation/integration.md) | What the back expects from its container, Nginx and Docker Compose |

### What the application does

| Page | Content |
|---|---|
| [How the back works](docs/application/how-it-works.md) | Path of a request, code, security, database and logs |
| [Health checks](docs/application/health-checks.md) | What each health check verifies, and who can call it |
| [Swagger](docs/application/swagger.md) | See and try the routes, and how it works behind Nginx |

### Other repositories

| Page | Content |
|---|---|
| [Pipelines](https://github.com/Radjquit/btg_infra/blob/main/docs/cicd/pipelines.md) | What runs on a pull request, and how a commit reaches the VPS (in `btg_infra`) |
| [Pipeline jobs](https://github.com/Radjquit/btg_shared/blob/main/docs/ci/pipeline-jobs.md) | What each job of the pipeline does, and when it fails (in `btg_shared`) |

`CLAUDE.md` and `.claude/skills/back` hold the rules that Claude follows in this repository.
