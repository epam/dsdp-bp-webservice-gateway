# AGENTS.md — bp-webservice-gateway

## Project Overview

**bp-webservice-gateway** is a Java 21 / Spring Boot 4.1.x REST/SOAP gateway microservice that
brokers business process (BP) start requests from external systems to Camunda BPMS. It exposes
two primary endpoint families:

- **Unified REST** (`POST /api/start-bp`, `POST /api/start-bp/{key}`) — JWT-protected, requires `X-Access-Token` header
- **Unified SOAP** (`POST /ws`) — Spring-WS endpoint; WSDL at `GET /ws/bpWebservice.wsdl`

This is a single-module Java/Maven project. It integrates with:
- **Camunda BPMS** — for process execution (via ddm-bpm-client)
- **Keycloak** — for identity & access management (token validation via ddm-idm-client)
- **Digital Signature Service** — for document signing (provider: `dso` or `nop`)
- **Form Data Storage** — external parameter/variable storage (via ExternalContextService)
- **External Context Service** — for persisting application parameters and context

---

## Build Commands

```bash
# Compile and run unit tests:
mvn clean install

# Build without any tests:
mvn clean install -DskipTests

# Run the application locally (requires -P nexus for dependencies):
mvn spring-boot:run -P nexus

# Build fat JAR (deployable):
mvn clean package -P nexus

# Build without tests:
mvn clean package -DskipTests -P nexus

# Code coverage report:
mvn clean test jacoco:report
# Report: target/site/jacoco/index.html
```

---

## Test Commands

### Unit Tests (`*Test.java` under `src/test/java`)

Processed by **maven-surefire-plugin**.

```bash
# Run all unit tests:
mvn test

# Run a single test class:
mvn test -Dtest=StartBpControllerTest

# Run a single test method:
mvn test -Dtest="StartBpControllerTest#shouldStartBusinessProcess"

# Run tests matching a pattern:
mvn test -Dtest="*Signature*"
```

### Test Dependencies

Tests use **WireMock** (v3.3.1) for mocking external HTTP services:
- Camunda BPMS API
- Keycloak authentication endpoints
- Digital Signature Service
- External Context Service
- Form Data Storage

---

## Code Style Guidelines

### Language & Tooling

- **Java 21** — use modern features (records for value objects, sealed classes where appropriate,
  text blocks for multi-line strings).
- **Spring Boot 4.1.x** — prefer constructor injection with `@RequiredArgsConstructor` (Lombok)
  or explicit constructors.
- **Google Java Style** — enforced via `maven-checkstyle-plugin` (config: `google_checks.xml`).
- **Spring-WS** — for SOAP support with JAXB marshalling and auto-generated WSDL from XSD schema.

### Naming Conventions

| Element | Style | Example |
|---|---|---|
| Classes/Interfaces | `PascalCase` | `StartBpService` |
| Methods/fields | `camelCase` | `startBusinessProcess` |
| Constants | `UPPER_SNAKE_CASE` | `BUSINESS_PROCESS_KEY` |
| Packages | `lowercase.dotted` | `com.epam.digital.data.platform` |
| Unit test class | suffix `Test` | `StartBpServiceTest` |
| Integration test class | suffix `IT` | `StartBpControllerIT` |

### Package Structure

Base package: `com.epam.digital.data.platform.bpwebservice`

```
config/            — @Configuration classes (properties, digital signature, keycloak, etc.)
controller/        — @RestController for REST endpoints (StartBpController)
dto/               — data transfer objects (BusinessProcessStartDataRequest, etc.)
exception/         — domain exceptions and @RestControllerAdvice handlers
service/           — @Service business logic (StartBpService, DigitalSignatureService)
util/              — utility classes (AccessTokenProvider, TokenProvider)
wsendpoint/        — Spring-WS SOAP endpoint (StartBpEndpoint)
constant/          — application constants
interceptor/       — HTTP interceptors (AccessTokenRequestInterceptor)
```

### Imports

1. Project-local classes (`com.epam.digital.*`)
2. External library classes (Spring, etc.)
3. JDK classes (`java.*`, `jakarta.*`)
4. Static imports last (test files: `Assertions.*`, `Mockito.*`)

Avoid wildcard imports.

### Dependency Injection

Use **constructor injection** for all dependencies. Spring will auto-wire them.

```java
@Service
@RequiredArgsConstructor
public class StartBpService {
  private final BpmsClient bpmsClient;
  private final DigitalSignatureService signatureService;
}
```

Or use explicit constructor:

```java
@Service
public class StartBpService {
  private final BpmsClient bpmsClient;
  
  public StartBpService(BpmsClient bpmsClient) {
    this.bpmsClient = bpmsClient;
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

- Custom exceptions for domain errors (BpmsConnectionException, DsoSignatureException, NoSuchBusinessProcessDefinedException)
- Centralized error handling via `@RestControllerAdvice` in RestExceptionHandler
- Return appropriate HTTP status codes: 200 OK, 201 Created, 400 Bad Request, 404 Not Found, 500 Internal Server Error
- WireMock stubs external service failures in tests

### Model Classes

DTOs for request/response: `BusinessProcessStartDataRequest`, `BusinessProcessStartResponse`, `BusinessProcessStartVariableRequest`.
DTO classes are excluded from code coverage requirements (see pom.xml `<sonar.coverage.exclusions>`).

### OpenAPI Annotations

Use SpringDoc OpenAPI annotations to generate API documentation:

```java
@PostMapping("/start-bp")
@Operation(summary = "Start a business process")
@ApiResponse(responseCode = "200", description = "Business process started successfully")
@ApiResponse(responseCode = "404", description = "Business process definition not found")
@ApiResponse(responseCode = "422", description = "Missing required input parameter")
public BusinessProcessStartResponse startBp(@RequestBody BusinessProcessStartDataRequest request) {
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
class StartBpServiceTest {
  @InjectMocks StartBpService service;
  @Mock BpmsClient bpmsClient;
  @Mock DigitalSignatureService signatureService;
  
  @Test
  void shouldStartBusinessProcess() {
    var request = new BusinessProcessStartDataRequest(/* ... */);
    doReturn(/* response */).when(bpmsClient).startProcess(any());
    
    var result = service.startProcess(request);
    
    assertThat(result).isNotNull();
    verify(bpmsClient).startProcess(any());
  }
}
```

- Use `doReturn(…).when(mock).method(…)` or `when(…).thenReturn(…)` interchangeably.
- Use `doThrow(…).when(mock).method(…)` for exception scenarios.
- Assert with `assertThat(…)` (AssertJ).
- Use `ArgumentCaptor` to verify argument values passed to mocks.
- One behavior per test; descriptive test names (e.g., `shouldStartBusinessProcess()`).

### Integration Tests

Test controllers + services with WireMock stubs. Verify HTTP requests/responses and payload handling.

```java
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
class StartBpControllerIT {
  @Autowired MockMvc mockMvc;
  @Autowired WireMockServer wireMockServer;

  @Test
  void shouldStartProcessViaRest() throws Exception {
    var response = mockMvc.perform(post("/api/start-bp")
        .header("X-Access-Token", "valid-jwt")
        .contentType(APPLICATION_JSON)
        .content(/* JSON payload */))
      .andExpect(status().isOk());
  }
}
```

- Annotate with `@SpringBootTest(webEnvironment = RANDOM_PORT)` + `@ActiveProfiles("test")`.
- Use WireMock to stub external services (Camunda, Keycloak, etc.).
- Execute HTTP calls via `MockMvc`.
- Test both REST and SOAP endpoints.
- Clean up stubs after each test.

---

## Service Classes and Architecture

### Core Services

| Service | Location | Responsibility |
|---|---|---|
| **StartBpService** | `service/StartBpService.java` | Implements StartBpPort interface; orchestrates the full BP start workflow: validates definition, extracts input parameters, signs if required, stores parameters externally, calls BPMS, returns output |
| **StartBpPort** | `service/StartBpPort.java` | Interface; abstraction used by both REST controller and SOAP endpoint |
| **DigitalSignatureService** | `service/DigitalSignatureService.java` | Interface defining signature contract |
| **DsoDigitalSignatureService** | `service/DsoDigitalSignatureService.java` | DSO-based signing implementation; uses DigitalSealClient |
| **AccessTokenProvider** | `util/AccessTokenProvider.java` | Retrieves client access tokens from Keycloak via IdmService |
| **TokenProvider** | `util/TokenProvider.java` | Interface for token retrieval abstraction |

### Configuration Classes

| Configuration | File | Purpose |
|---|---|---|
| **BpWebserviceConfiguration** | `config/` | Core Spring-WS config; enables SOAP; configures MessageDispatcherServlet; defines WSDL bean from XSD |
| **DigitalSignatureConfig** | `config/` | DSO provider: conditional on `digital-signature.provider=dso` |
| **NopDigitalSignatureConfig** | `config/` | No-op provider: conditional on `digital-signature.provider=nop`; used for local dev |
| **ExternalContextServiceConfig** | `config/` | External storage integration; Feign clients; StorageServiceFactory |
| **KeycloakClientConfig** | `config/` | Keycloak client; IdmService bean |
| **BraveConfig** | `config/` | OpenTelemetry tracing (auto-configured by Spring Boot 4) |
| **OpenApiConfig** | `config/` | OpenAPI/Swagger documentation |

### DTO Classes

| DTO | Purpose |
|---|---|
| **BusinessProcessStartDataRequest** | REST request; contains `businessProcessDefinitionKey` and `startVariables` (Map) |
| **BusinessProcessStartVariableRequest** | REST request for `/api/start-bp/{key}` endpoint; only `startVariables` |
| **BusinessProcessStartResponse** | Response (REST & SOAP); contains `resultVariables` (Map) |
| **StartBpRequest** | SOAP request; JAXB-annotated; XSD-mapped |
| **StartBpResponse** | SOAP response; JAXB-annotated; wrapped in JAXBElement |

All DTOs provide defensive copying and immutable map views to prevent external mutation.

### Exception Hierarchy

| Exception | HTTP Status | SOAP | Purpose |
|---|---|---|---|
| **BpmsConnectionException** | 500 | SERVER_ERROR | BPMS client failure |
| **DsoSignatureException** | 500 | SERVER_ERROR | Digital Signature Service failure |
| **KeycloakAuthException** | 500 | SERVER_ERROR | Keycloak token retrieval failure |
| **StorageConnectionException** | 500 | SERVER_ERROR | External storage service failure |
| **NoSuchBusinessProcessDefinedException** | 404 | CLIENT | BP definition not found in whitelist |
| **MissedRequiredBusinessProcessInputParameterException** | 422 | CLIENT | Required input variable missing |

All exceptions annotated with `@SoapFault` for SOAP compatibility.

---

## REST Endpoints

### POST /api/start-bp
Unified REST endpoint; requires `businessProcessDefinitionKey` in request body.

**Request:**
```json
{
  "businessProcessDefinitionKey": "my-process",
  "startVariables": {
    "var1": "value1",
    "var2": null
  }
}
```

**Response (200 OK):**
```json
{
  "resultVariables": {
    "result1": "output1",
    "result2": null
  }
}
```

**Other Codes:**
- 404: BP definition not found
- 422: Missing required variable
- 500: Internal server error

### POST /api/start-bp/{key}
Per-BP REST endpoint; business process key in URL path, only `startVariables` in body.

**Request:**
```json
{
  "startVariables": {
    "var1": "value1"
  }
}
```

**Response:** Same as `/api/start-bp`

---

## SOAP Endpoint

### StartBpEndpoint
- **Annotation:** `@Endpoint` (Spring-WS)
- **Method:** `startBp(@RequestPayload StartBpRequest request)`
- **WSDL:** Available at `GET /ws/bpWebservice.wsdl`
- **Flow:**
  1. Converts SOAP StartBpRequest to BusinessProcessStartDataRequest
  2. Calls StartBpService.startBp()
  3. Converts BusinessProcessStartResponse to SOAP StartBpResponse
  4. Wraps in JAXBElement via ObjectFactory

### ObjectFactory
- **Annotations:** `@Component`, `@XmlRegistry`
- **Purpose:** JAXB factory for creating JAXBElement wrappers

---

## Business Process Configuration

**BusinessProcessProperties** — contains:
- `processDefinitionId`: unique identifier
- `startVars`: required input variables (List)
- `returnVars`: variables to extract from completion (List)
- `requiresSignature`: whether to sign input parameters

**InboundIntegrationsBusinessProcessProperties** — loads from YAML:
```yaml
inbound:
  process_definitions:
    - processDefinitionId: my-process
      startVars: [var1, var2]
      returnVars: [result1]
      requiresSignature: false
```
O(1) HashMap lookup via `BusinessProcessPropertiesFinder` strategy.

---

## Configuration & Profiles

| Profile | Purpose | Config File |
|---|---|---|
| *(default)* | Production / k8s | `application.yml` |

### Key Configuration Properties

```yaml
server:
  port: 8080

platform:
  security:
    enabled: true
    whitelist:
      - /ws/**
      - /swagger
      - /v3/api-docs/**
      - /swagger-ui/**
      - /actuator/**

# "dso" = use digital-signature-service-client (DigitalSignatureOverrideConfig).
# "nop" = no-op stub (NopDigitalSignatureConfig from core-image); use for local dev.
digital-signature:
  provider: nop

storage:
  application-context:
    type: external
  externalContext:
    service:
      base-url: http://localhost:8081

# No BPs configured by default; override via ConfigMap in production
inbound:
  process_definitions: []

# Runtime overrides expected from Kubernetes ConfigMap:
# bpms.url, digital-signature-service.url, keycloak.*,
# storage.externalContext.service.base-url,
# digital-signature.provider: dso
# inbound.process_definitions[]
```

## Local Development

### Prerequisites

- Java 21 JDK
- Maven 3.8+
- Docker (for backend services)

### Running the Application

```bash
# Terminal 1: Run the application with local profile
mvn spring-boot:run -Dspring-boot.run.profiles=local -P nexus

# Application starts on http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
# Health check: http://localhost:8080/actuator/health
# WSDL: http://localhost:8080/ws/bpWebservice.wsdl
```

### Key Endpoints

- `POST /api/start-bp` — start business process (unified endpoint)
- `POST /api/start-bp/{key}` — start business process by key
- `POST /ws` — SOAP endpoint
- `GET /ws/bpWebservice.wsdl` — WSDL definition
- `GET /swagger-ui.html` — OpenAPI documentation
- `GET /actuator/health` — health check

---

## Troubleshooting

### Build Hangs on Checkstyle

- Run `mvn clean` to clear cache
- Run `mvn checkstyle:check` in isolation to see violations

### WireMock Port Conflicts

- Ensure ports used by WireMock stubs are available
- Check test logs for actual port assignments
- Increase port range in test configuration if needed