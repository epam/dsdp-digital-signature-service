# AGENTS.md — digital-signature-service

## Project Overview

**digital-signature-service** is a Java 21 / Spring Boot 4.1.x REST microservice that provides
provider-agnostic digital signature operations. It is a unified facade for cryptographic 
signatures across multiple providers (stub, ASAN IMZA, etc.). It is a Maven multi-module project 
with four modules:

- `digital-signature-service-api` — SPI interfaces, models, and exceptions. No Spring Boot runtime dependency — usable by any JVM project.
- `digital-signature-service-core` — REST controllers, stub implementations, and Spring Boot auto-configuration. Plain library JAR.
- `digital-signature-service-client` — Feign HTTP clients for cross-service integration.
- `digital-signature-service-app` — Runnable Spring Boot assembly that depends on core.

This is a pure Java/Maven project with no database/persistence layer. Signatures are created,
validated, and verified through provider-specific SPI implementations.

---

## Build Commands

```bash
# Compile and run unit tests (fast):
mvn clean install

# Full build including integration tests:
mvn clean verify

# Build without any tests:
mvn clean install -DskipTests

# Build a specific module only:
mvn clean install -pl digital-signature-service-core

# Build with Nexus profile (for external dependencies):
mvn clean package -P nexus

# Run the application locally:
mvn spring-boot:run -pl digital-signature-service-app
# or after building:
java -jar digital-signature-service-app/target/digital-signature-service-app-*.jar

# Docker build:
docker build -t digital-signature-service .

# Code coverage report:
mvn clean test jacoco:report
# Report: target/site/jacoco/index.html
```

---

## Test Commands

### Unit Tests (`*Test.java` under `src/test/java`)

Processed by **maven-surefire-plugin**.

```bash
# Run all unit tests across all modules:
mvn test

# Run all unit tests in a specific module:
mvn test -pl digital-signature-service-core

# Run a single test class:
mvn test -pl digital-signature-service-core -Dtest=DigitalSignatureControllerTest

# Run a single test method:
mvn test -pl digital-signature-service-core -Dtest="DigitalSignatureControllerTest#shouldSignData"

# Run tests matching a pattern:
mvn test -pl digital-signature-service-core -Dtest="*Controller*"
```

### Integration Tests (`*IT.java` under `src/it/java`)

Processed by **maven-failsafe-plugin**; require `mvn verify`.

```bash
# Run all integration tests:
mvn verify -pl digital-signature-service-core

# Run a single IT class:
mvn verify -pl digital-signature-service-core -Dit.test=DigitalSignatureControllerIT

# Run a single IT method:
mvn verify -pl digital-signature-service-core -Dit.test="DigitalSignatureControllerIT#shouldSignData"

# Skip integration tests:
mvn verify -DskipITs
```

### Note on No-Database Design

This project has **no embedded database** (no MongoDB, H2, or other persistence layer).
Integration tests verify HTTP response codes and business logic behavior directly without
database setup. Unit tests mock SPI service implementations.

---

## Code Style Guidelines

### Language & Tooling

- **Java 21** — use modern features (records for value objects, sealed classes where appropriate,
  text blocks for multi-line strings).
- **Spring Boot 4.1.x** — prefer constructor injection with `@RequiredArgsConstructor` (if using
  Lombok) or explicit constructors.
- **Google Java Style** — enforced via `maven-checkstyle-plugin` (config: `google_checks.xml`).
- **Cryptography** — BouncyCastle 1.84 for crypto operations.
- **HTTP Clients** — OpenFeign for inter-service communication.

### Naming Conventions

| Element | Style | Example |
|---|---|---|
| Classes/Interfaces | `PascalCase` | `DigitalSignatureController` |
| Methods/fields | `camelCase` | `signData` |
| Constants | `UPPER_SNAKE_CASE` | `JWT_FORMAT_REGEX` |
| Packages | `lowercase.dotted` | `com.epam.digital.data.platform.dso` |
| Unit test class | suffix `Test` | `DigitalSignatureControllerTest` |
| Integration test class | suffix `IT` | `DigitalSignatureControllerIT` |

### Package Structure

Base package: `com.epam.digital.data.platform.dso`

```
controller/        — @RestController REST endpoints (DigitalSignatureController, DigitalKeyController, etc.)
service/           — @Service business logic, SPI implementations (stub)
config/            — @Configuration classes (Spring Boot autoconfiguration, OpenAPI)
exception/         — Exception handlers and custom exceptions
spi/api/           — Provider-agnostic SPI interfaces (KeyService, SignatureFileService, etc.)
```

Main endpoints:
- `DigitalSignatureController` — signature operations
- `DigitalKeyController` — key management
- `DigitalSealController` — seal/timestamp operations
- `DigitalSignatureFileController` — file signing

### Imports

1. Project-local classes (`com.epam.digital.*`)
2. External library classes (Spring, MongoDB, etc.)
3. JDK classes (`java.*`, `jakarta.*`)
4. Static imports last (test files: `Assertions.*`, `Mockito.*`)

Avoid wildcard imports.

### Dependency Injection

Use **constructor injection** for all dependencies. Spring will auto-wire them.

```java
@Service
@RequiredArgsConstructor
public class DigitalSignatureService {
  private final SignatureContainerService signatureContainerService;
  private final ResponseMapperService responseMapperService;
}
```

Or use explicit constructor:

```java
@Service
public class DigitalSignatureService {
  private final SignatureContainerService signatureContainerService;
  
  public DigitalSignatureService(SignatureContainerService signatureContainerService) {
    this.signatureContainerService = signatureContainerService;
  }
}
```

Never use `@Autowired` field injection.

### Type Annotations & Generics

- Use standard JDK generics (`List<T>`, `Optional<T>`, `Map<K,V>`, `Set<T>`). No Guava collections.
- Java records can be used for immutable value objects.
- Prefer `var` for local variables when type is clear from context.

### Logging

Use SLF4J via Lombok's `@Slf4j`. Follow this level convention:

| Level | When |
|---|---|
| `log.info(...)` | Method entry/exit at business level |
| `log.debug(...)` | Internal execution steps, state changes |
| `log.warn(...)` | Non-fatal issues (e.g., document not found) |
| `log.error(...)` | Unexpected exceptions or failures |

Log entry/exit of public service methods at `info` level with relevant IDs (e.g., app ID, step ID).

### Error Handling

- Let SPI implementation exceptions bubble up (they are handled by RestExceptionHandler).
- Return appropriate HTTP status codes: 200 OK, 201 Created, 204 No Content, 400 Bad Request, 404
  Not Found, 409 Conflict, 500 Internal Server Error.
- Error handler provides consistent error response format.

### Model Classes

Model classes and DTOs use Lombok annotations (`@Data`, `@Builder`, etc.) to reduce boilerplate.
Model classes are excluded from code coverage requirements (see pom.xml
`<sonar.coverage.exclusions>`).

### OpenAPI Annotations

Use SpringDoc OpenAPI annotations to generate API documentation:

```java
@GetMapping("/{appId}")
@Operation(summary = "Fetch application var by ID")
@ApiResponse(responseCode = "200", description = "Application var found")
@ApiResponse(responseCode = "404", description = "Application var not found")
public ApplicationVar getApplicationVar(@PathVariable String appId) {
  // ...
}
```

Swagger UI auto-generated at `/swagger-ui.html`.

---

## Testing Conventions

### Unit Tests

Test service/business logic in isolation. Mock repositories and external dependencies.

```java
@ExtendWith(MockitoExtension.class)
class DigitalSignatureControllerTest {
  @InjectMocks DigitalSignatureController controller;
  @Mock SignatureContainerService signatureContainerService;
  @Mock ResponseMapperService responseMapperService;
  
  @Test
  void shouldSignData() {
    var request = new SignInfoRequestDto(/* ... */);
    var response = new SignDataResponseDto(/* ... */);
    doReturn(response).when(responseMapperService).mapToSignDataResponse(any());
    
    var result = controller.sign(request);
    
    assertThat(result).isNotNull();
    verify(signatureContainerService).sign(any());
  }
}
```

- Use `doReturn(…).when(mock).method(…)` or `when(…).thenReturn(…)` interchangeably.
- Use `doThrow(…).when(mock).method(…)` for exception scenarios.
- Assert with `assertThat(…)` (AssertJ).
- Use `ArgumentCaptor` to verify argument values passed to mocks.
- One behavior per test; descriptive test names (e.g., `shouldSignData()`).

### Integration Tests

Test controllers + services against real HTTP. Verify HTTP responses and signature operations.

```java
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
class DigitalSignatureControllerIT {
  @Autowired MockMvc mockMvc;
  @Autowired SignatureContainerService signatureContainerService;

  @Test
  void shouldSignData() throws Exception {
    var response = mockMvc.perform(post("/api/esignature/sign")
        .contentType(APPLICATION_JSON)
        .content(/* JSON payload */))
      .andExpect(status().isOk());
  }
}
```

- Annotate with `@SpringBootTest(webEnvironment = RANDOM_PORT)` + `@ActiveProfiles("test")`.
- Execute HTTP calls via `MockMvc` or `RestTemplate`.
- Mock SPI service implementations for providers.
- Test fixtures (JSON payloads) can live in `src/it/resources/` if needed.

---

## Configuration & Profiles

| Profile | Purpose | Config file |
|---|---|---|
| *(default)* | Production / k8s | `application.yaml` |
| `test` | Integration tests | `src/it/resources/application-test.yaml` |

### Key Configuration Properties

This service is stateless and has no database layer. Configuration focuses on provider selection
and security settings:

```yaml
spring:
  application:
    name: digital-signature-service

digital-signature:
  provider: stub  # Options: stub, asan, nop
```

## Local Development

### Prerequisites

- Java 21 JDK
- Maven 3.8+
- Docker (for building/running containerized application)

### Running the Application

```bash
# Compile and run tests:
mvn clean install

# Run the application locally:
mvn spring-boot:run -pl digital-signature-service-app

# Application starts on http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
# Health check: http://localhost:8080/actuator/health
```

### Main Endpoints

- `POST /api/esignature/sign` — create digital signature
- `POST /api/esignature/verify` — verify signature validity
- `POST /api/esignature/validate` — validate signature container
- `POST /api/esignature/verify-subject` — verify signature subject/signer
- `GET /api/esignature/owner` — get signature owner information
- `POST /api/files/sign` — sign file contents
- `GET /api/keys/certificate` — get key certificate
- `POST /api/seal/timestamp` — add timestamp to signature

Exact endpoints and request/response formats defined in controllers. Use Swagger UI for detailed API documentation.

---

## Troubleshooting

### MongoDB Connection Error

```
MongoTimeoutException: ...
```

- **Check**: Is MongoDB running? `docker ps | grep mongo`
- **Check**: Correct connection URI in `application.yaml`
- **Solution**: Start MongoDB with the docker command above

### Build Hangs on Checkstyle

- Run `mvn clean` to clear cache
- Run `mvn checkstyle:check` in isolation to see violations

### Test Failure with Embedded MongoDB

```
Cannot bind to port 27017
```

- Ensure no other MongoDB instance is running locally
- Flapdoodle will select a random port if 27017 is unavailable (check test logs)