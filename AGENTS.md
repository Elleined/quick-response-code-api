# AGENTS.md

## Stack & Commands
- **Java:** 25 (Gradle toolchain)
- **Framework:** Spring Boot 4.2.1 (Gradle Groovy DSL, wrapper `9.9.4`)
- **Build & Test:**
  - Windows: `.\gradlew.bat build --no-daemon`
  - macOS / Linux: `./gradlew build --no-daemon`
- **Static Analysis:** Error Prone `4.4.0` + NullAway `0.14.4` (JSpecify mode enabled on `com.elleined`, disabled on tests).

## Architecture & Conventions
- Package root: `com.elleined.quickresponsecodeapi`
- Feature packages (`code/`, `reader/`): Shared concrete `GeneratorService` (backed by `MultiFormatWriter`) and per-format subpackages (`code128/`, `ean13/`, `pdf417/`, `qr/`, `upc/`) each containing a `*Controller` (`GET /generate`), plus `reader/` (`ReaderController` `POST /read`, `ReaderService`).
- Config (`config/`): `ApplicationConfig.java` (`MultiFormatWriter` bean and `BufferedImageHttpMessageConverter`) and `CORSConfig.java`.
- Exceptions (`exception/`): `ExceptionController.java`.
- Prefer constructor injection and keep `ALLOWED_ORIGINS` comma-separated with no spaces.

## Security & Environment
- Never commit `.env` files; use `deployment/dev/.env.example` and `deployment/prod/.env.example`.
- All configuration uses `${VAR:default}` fallbacks in `src/main/resources/application.properties`.
- `CORSConfig` allows `GET` and `POST` (`HttpMethod.GET.name()`, `HttpMethod.POST.name()`).

## Testing
- Unit and integration tests live under `src/test/java/com/elleined/quickresponsecodeapi/` (JUnit 5, Mockito, MockMvc).
