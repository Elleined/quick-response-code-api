# AGENTS.md

## Stack & Commands
- **Java:** 25 (Gradle toolchain)
- **Framework:** Spring Boot 4.2.0 (Gradle Groovy DSL, wrapper `9.9.4`)
- **Build & Test:**
  - Windows: `.\gradlew.bat build --no-daemon`
  - macOS / Linux: `./gradlew build --no-daemon`
- **Static Analysis:** Error Prone `4.4.0` + NullAway `0.14.4` (JSpecify mode enabled on `com.elleined.qrcodeapi`, disabled on tests).

## Architecture & Conventions
- Package root: `com.elleined.qrcodeapi`
- Controllers (`controller/`): REST endpoints for generating QR Code, Code 128, EAN-13, PDF 417, UPC-A, and reading codes (`controller/reader/`). All currently expose `GET` endpoints.
- Services (`service/`): Barcode/QR generation and decoding using ZXing (`com.google.zxing:core` and `javase`).
- Config (`config/`, `CORSConfig.java`): ZXing reader/writer beans and CORS configuration.
- Prefer constructor injection and keep `ALLOWED_ORIGINS` comma-separated with no spaces.

## Security & Environment
- Never commit `.env` files; use `deployment/dev/.env.example` and `deployment/prod/.env.example`.
- All configuration uses `${VAR:default}` fallbacks in `src/main/resources/application.properties`.
- `CORSConfig` only allows `GET` (`HttpMethod.GET.name()`).

## Testing & Skills
- Companion skills live under `.agents/skills/` (tracked in `skills-lock.json`).
