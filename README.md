# quick-response-code-api

A stateless Spring Boot REST API for generating and reading 1D and 2D barcodes (QR Code, Code 128, EAN-13, PDF 417, UPC-A) powered by Google ZXing.

## Tech Stack
- **Java:** 25
- **Framework:** Spring Boot 4.2.1
- **Build Tool:** Gradle 9.9.4 (Groovy DSL, wrapper included)
- **Libraries:** Google ZXing 3.6.0, Springdoc OpenAPI 3.3.1, Spring Actuator
- **Static Analysis:** Error Prone 4.4.0, NullAway 0.14.4 (JSpecify mode)

## Prerequisites
- JDK 25
- Docker & Docker Compose (for production deployment)
- Git

## Project Structure
```text
.
├── .github/
│   ├── workflows/ci.yml
│   └── dependabot.yml
├── deployment/
│   ├── dev/.env.example
│   └── prod/
│       ├── .env.example
│       └── docker-compose.yaml
├── src/
│   └── main/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── Dockerfile
├── AGENTS.md
└── BRIEF.md
```
> Note: `.env` files are gitignored. Copy them from the corresponding `.env.example` files before running.

## Configuration & Environment Variables

| Variable | Dev Default | Prod Example | Description |
| :--- | :--- | :--- | :--- |
| `PORT` | `8090` | `8091` | HTTP server port |
| `LOG_LEVEL` | `DEBUG` | `INFO` | Application logging level |
| `ALLOWED_ORIGINS` | `http://localhost:3000,...` | `https://your-frontend.example.com` | Comma-separated CORS origins (no spaces) |
| `ALLOWED_METHODS` | `GET,POST` | `GET,POST` | Comma-separated CORS HTTP methods (no spaces) |
| `HEALTH_SHOW_DETAILS` | `always` | `never` | Actuator health endpoint detail visibility |
| `SPRING_OPENAPI_ENABLED` | `true` | `false` | Enables Swagger UI and OpenAPI docs |
| `MAX_FILE_SIZE` | `5MB` | `5MB` | Max uploaded image file size for `/read` |
| `MAX_REQUEST_SIZE` | `5MB` | `5MB` | Max multipart request size for `/read` |
| `IMAGE_TAG` | — | `latest` | Docker image tag |
| `CONTAINER_NAME` | — | `quick-response-code-api` | Docker container name |
| `NETWORK_NAME` | — | `prod-quick-response-code-api-network` | Docker network name |
| `TZ` | — | `Asia/Manila` | Container timezone |
| `UID` / `GID` | — | `1000` / `1000` | Non-root container user/group IDs |

## Setup & Running in Development Mode
1. Copy the dev environment template:
   - **macOS / Linux:** `cp deployment/dev/.env.example deployment/dev/.env`
   - **Windows (PowerShell):** `Copy-Item deployment/dev/.env.example deployment/dev/.env`
2. Open the project in your IDE and run `QuickResponseCodeAPIApplication` (optionally loading `deployment/dev/.env` in your Run Configuration — defaults are already zero-config).
3. Verify health:
   ```text
   http://localhost:8090/api/v2/quick-response-code-api/actuator/health
   ```
   Expected response: `{"status":"UP"}`

## Setup & Running in Production Mode (Docker)
1. Copy the prod environment template:
   ```bash
   cp deployment/prod/.env.example deployment/prod/.env
   ```
2. Update `deployment/prod/.env`:
   - Set `ALLOWED_ORIGINS` to your production frontend URL(s) (comma-separated, no spaces).
   - Set `UID` and `GID` (e.g., from `id -u` and `id -g`) for the non-root `read_only: true` container.
   - Verify `PORT=8091`, `IMAGE_TAG=latest`, and `SPRING_OPENAPI_ENABLED=false`.
3. Pull and start the container from `deployment/prod/`:
   ```bash
   docker compose pull
   docker compose up -d
   ```
4. Check status and logs:
   ```bash
   docker compose ps
   docker compose logs -f
   ```
5. Verify health:
   ```text
   http://localhost:8091/api/v2/quick-response-code-api/actuator/health
   ```
   Expected response: `{"status":"UP"}`
6. Day-2 operations:
   - Stop: `docker compose down`
   - Update: `docker compose pull && docker compose up -d`

## Access API Endpoints Easily
- Dev Swagger UI: `http://localhost:8090/api/v2/quick-response-code-api/swagger-ui/index.html`

---

## Code Quality

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/quality_gate?project=Elleined_quick-response-code-api)](https://sonarcloud.io/summary/overall?id=Elleined_quick-response-code-api)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_quick-response-code-api&metric=reliability_rating)](https://sonarcloud.io/summary/overall?id=Elleined_quick-response-code-api)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_quick-response-code-api&metric=sqale_rating)](https://sonarcloud.io/summary/overall?id=Elleined_quick-response-code-api)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_quick-response-code-api&metric=security_rating)](https://sonarcloud.io/summary/overall?id=Elleined_quick-response-code-api)
