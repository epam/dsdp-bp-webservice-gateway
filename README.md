# bp-webservice-gateway

SOAP/REST gateway for starting Camunda business processes from external systems. Exposes three
endpoint families:

- **Unified REST** (`POST /api/start-bp`) — JWT-protected, handled by the gateway's
  `StartBpController`
- **Unified SOAP** (`POST /ws`) — Spring-WS endpoint, WSDL at `GET /ws/bpWebservice.wsdl`
- **Per-BP CXF endpoints** (`/per-bp/rest/{bpName}/start-bp`, `/per-bp/soap/{bpName}/start-bp`) —
  dynamic endpoints created at startup for each entry in `bp-gateway.endpoints`; support
  per-endpoint auth and rate limiting

## Prerequisites

- Java 21
- Maven 3.8+. The build commands below require a configured `nexus` Maven profile.

## Build

```bash
mvn clean package -P nexus
```

Skip tests:

```bash
mvn clean package -DskipTests -P nexus
```

Run tests with coverage report:

```bash
mvn test -P nexus
# Coverage report: target/site/jacoco/index.html
```

## Running Locally

The service requires several backing services. For local development all remote calls can be
stubbed via `nop` providers and mock URLs.

### 1. Minimal `application-local.yml`

Place it alongside `src/main/resources/application.yml` (or provide via
`--spring.config.additional-location`):

```yaml
bpms:
  url: http://localhost:8081

digital-signature:
  provider: nop       # disable real signing

keycloak:
  url: http://localhost:8082/auth
  realm: local-realm
  client-id: bp-webservice-gateway
  client-secret: secret

storage:
  form-data:
    type: ceph
  backend:
    ceph:
      http-endpoint: http://localhost:9000
      access-key: minioadmin
      secret-key: minioadmin
      bucket: form-data

inbound:
  process_definitions:
    - process_definition_id: my-process
      start_vars: [inputVar]
      return_vars: [resultVar]
      requires_signature: false

bp-gateway:
  public-base-url: http://localhost:8080
  endpoints:
    - bpName: my-process
      authEnabled: false
      rateLimit:
        enabled: false
```

### 2. Run

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local -P nexus
```

Service starts on port 8080:
- `GET /ws/bpWebservice.wsdl` — unified SOAP WSDL
- `GET /per-bp/soap/my-process/start-bp?wsdl` — per-BP SOAP WSDL
- `POST /per-bp/rest/my-process/start-bp` — per-BP REST
- `GET /actuator/health`

## Deploying to an Environment

Packaged as a Spring Boot fat JAR deployed via the Helm chart in `deploy-templates/`.

### Required runtime configuration (Kubernetes ConfigMap / Secrets)

| Property | Description |
|----------|-------------|
| `bpms.url` | Camunda REST API base URL |
| `digital-signature-service.url` | Digital Signature Service base URL |
| `digital-signature.provider` | `dss` in production; `nop` for dev |
| `keycloak.url` | Keycloak base URL |
| `keycloak.realm` | Keycloak realm name |
| `keycloak.client-id` | Service account client ID |
| `keycloak.client-secret` | Service account client secret |
| `storage.form-data.type` | `ceph` (MinIO) or `redis` |
| `storage.backend.ceph.http-endpoint` | MinIO/Ceph S3 endpoint |
| `storage.backend.ceph.access-key` | S3 access key |
| `storage.backend.ceph.secret-key` | S3 secret key |
| `inbound.process_definitions` | List of allowed BP definitions |
| `bp-gateway.endpoints` | List of per-BP endpoint configurations |

### Helm deploy

```bash
helm upgrade --install bp-webservice-gateway deploy-templates/ \
  -f deploy-templates/values.yaml \
  -n <registry-namespace>
```

## Architecture

See `private/rpzm/bp-webservice-gateway-sad.md` for the full Software Architecture Document.

## Security

- `/api/**` — `X-Access-Token` JWT required (`@PreAuthorizeAnySystemRole`)
- `/ws/**` — whitelisted at application level; Kong enforces network-level controls
- `/per-bp/soap/**` — whitelisted at application level
- `/per-bp/rest/**` — optional JWT enforcement per endpoint (`authEnabled` flag)
- Rate limiting: in-memory fixed-window or sliding-window per endpoint

## Module Structure

```
src/main/java/.../bpwebservice/
├── BpWebserviceGatewayApplication.java
├── config/
│   ├── DigitalSignatureOverrideConfig.java   — activates DssDigitalSignatureService (provider=dss)
│   ├── PerBpEndpointConfig.java              — CXF servlet + per-BP server wiring
│   └── properties/BpGatewayProperties.java
├── endpoint/
│   ├── PerBpRestEndpoint.java                — JAX-RS REST endpoint (per BP)
│   ├── PerBpSoapEndpoint.java                — JAX-RS SOAP endpoint (per BP)
│   └── SoapBodyExtractor.java               — DOM-based SOAP parser utility
├── ratelimit/
│   ├── RateLimiter.java
│   ├── FixedWindowRateLimiter.java
│   └── SlidingWindowRateLimiter.java
├── service/
│   └── DssDigitalSignatureService.java       — wraps DigitalSealClient
└── wsendpoint/
    ├── StartBpEndpoint.java                  — Spring-WS @Endpoint
    ├── StartBpRequest.java / StartBpResponse.java
    └── ObjectFactory.java
```
