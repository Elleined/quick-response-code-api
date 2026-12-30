# BRIEF.md

## Purpose & Scope
`quick-response-code-api` is a stateless Spring Boot REST API for generating and reading 1D and 2D barcodes (QR Code, Code 128, EAN-13, PDF 417, UPC-A) using Google ZXing.

## Core Flows & Endpoints
All endpoints are served under `/api/v2/quick-response-code-api` and expose `GET` operations for generation and `POST` for reading:
- `/qr/generate` — generate QR Code (`image/png`)
- `/code-128/generate` — generate Code 128 barcode (`image/png`)
- `/ean-13/generate` — generate EAN-13 barcode (`image/png`)
- `/pdf-417/generate` — generate PDF 417 barcode (`image/png`)
- `/upc/generate` — generate UPC-A barcode (`image/png`)
- `/read` — decode a barcode/QR code from an image (`POST`, `multipart/form-data`)

## Key Design Decisions
- **Java 25 + Virtual Threads:** `spring.threads.virtual.enabled=true` for lightweight request handling.
- **Zero-config Dev Defaults:** `application.properties` provides `${VAR:default}` fallbacks so local IDE runs require no manual `.env` setup.
- **Hardened Prod Compose:** Runs non-root (`UID:GID`), `read_only: true`, `cap_drop: [ALL]`, `no-new-privileges:true`, resource limits, and JSON log rotation.
- **Static Analysis:** Error Prone + NullAway (JSpecify mode) enforce null-safety at compile time.

## Operations Snapshot
- **Dev:** Port `8090`, OpenAPI/Swagger enabled (`deployment/dev/.env.example`).
- **Prod:** Port `8091`, OpenAPI/Swagger disabled (`deployment/prod/.env.example`, `deployment/prod/docker-compose.yaml`).
- **Health Check:** `/api/v2/quick-response-code-api/actuator/health` returning `{"status":"UP"}`.
