# bp-webservice-gateway

![Version: 1.0.0](https://img.shields.io/badge/Version-1.0.0-informational?style=flat-square) ![Type: application](https://img.shields.io/badge/Type-application-informational?style=flat-square) ![AppVersion: 1.0.0](https://img.shields.io/badge/AppVersion-1.0.0-informational?style=flat-square)

SOAP/REST gateway for starting Camunda business processes from external systems

**Homepage:** <https://github.com/epam/dsdp-bp-webservice-gateway>

## Maintainers

| Name | Email | Url |
| ---- | ------ | --- |
| DEV Team |  |  |

## Source Code

* <https://github.com/epam/dsdp-bp-webservice-gateway>

## Values

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| affinity | object | `{}` | Pod affinity rules |
| automountServiceAccountToken | bool | `true` | Auto-mount service account token into pods |
| autoscaling | object | `{"enabled":false,"maxReplicas":10,"minReplicas":1,"targetCPUUtilizationPercentage":80}` | Horizontal Pod Autoscaler configuration |
| autoscaling.enabled | bool | `false` | Enable HPA |
| bpGateway | object | `{"endpoints":[],"publicBaseUrl":""}` | Per-BP CXF endpoint configuration |
| bpGateway.endpoints | list | `[]` | List of per-BP endpoint configurations |
| bpGateway.publicBaseUrl | string | `""` | Public base URL for per-BP WSDL generation |
| bpms.url | string | `"http://bpms:8080"` | Camunda REST API base URL |
| clusterName | string | `""` | Kubernetes cluster name (used in tracing labels) |
| container.extraEnvVars | string | `""` | Additional env vars injected into the container (Helm tpl string) |
| container.extraVolumeMounts | string | `""` | Additional volume mounts (Helm tpl string) |
| container.extraVolumes | string | `""` | Additional volumes (Helm tpl string) |
| container.livenessProbe | string | `"httpGet:\n  path: /actuator/health/liveness\n  port: {{ .Values.container.port }}\n  httpHeaders:\n    - name: X-B3-Sampled\n      value: \"0\"\nfailureThreshold: 10\ninitialDelaySeconds: 70\nperiodSeconds: 10\nsuccessThreshold: 1\ntimeoutSeconds: 5\n"` | Liveness probe configuration (Helm tpl string) |
| container.port | int | `8080` | Container HTTP port |
| container.readinessProbe | string | `"httpGet:\n  path: /actuator/health/readiness\n  port: {{ .Values.container.port }}\n  httpHeaders:\n    - name: X-B3-Sampled\n      value: \"0\"\nfailureThreshold: 30\ninitialDelaySeconds: 30\nperiodSeconds: 10\nsuccessThreshold: 1\ntimeoutSeconds: 1\n"` | Readiness probe configuration (Helm tpl string) |
| container.resources | object | `{"limits":{},"requests":{}}` | CPU/memory resource requests and limits |
| container.securityContext | object | `{}` | Container-level security context |
| container.startupProbe | string | `""` | Startup probe configuration (Helm tpl string, empty = disabled) |
| digitalSignature.provider | string | `"nop"` | Digital signature provider: "nop" (disabled) or "dso" (real DSO service) |
| dnsPolicy | string | `"ClusterFirst"` | DNS policy for pods |
| dnsWildcard | string | `"svc.cluster.local"` | Cluster DNS wildcard domain used to build hostnames |
| extraInitContainers | string | `""` | Additional init containers (Helm tpl string) |
| extraTrafficExcludeOutboundPorts | string | `"9000"` | Outbound ports excluded from Istio traffic interception |
| fullnameOverride | string | `""` | Override the full release name |
| global.deploymentMode | string | `nil` | Deployment mode ("development" enables Prometheus endpoint) |
| global.deploymentStrategy | string | `"Recreate"` | Deployment strategy for the rollout (e.g. Recreate, RollingUpdate) |
| global.imagePullSecrets | list | `[]` | Global image pull secrets (overrides image.pullSecrets when set) |
| global.imageRegistry | string | `""` | Override registry for all images |
| image.pullPolicy | string | `"IfNotPresent"` | Image pull policy |
| image.pullSecrets | list | `["regcred"]` | Image pull secrets |
| image.repository | string | `"bp-webservice-gateway"` | Docker image repository |
| image.tag | string | `"latest"` | Docker image tag |
| inbound | object | `{"processDefs":[]}` | Allowed inbound business process definitions |
| ingress.enabled | bool | `true` | Enable ingress |
| ingress.ingressClassName | string | `""` | Ingress class name |
| istio.sidecar.enabled | bool | `true` | Inject Istio sidecar proxy |
| istio.sidecar.requestsLimitsEnabled | bool | `true` | Enable CPU/memory limits on the Istio proxy |
| istio.sidecar.resources | object | `{"limits":{},"requests":{}}` | Istio proxy resource limits/requests |
| keycloak | object | `{"certificatesEndpoint":"/protocol/openid-connect/certs","client":{"id":"bp-webservice-gateway","secretKey":"clientSecret","secretName":"keycloak-client-bp-webservice-gateway-secret"},"realms":{"admin":"admin","citizen":"citizen-portal","officer":"officer-portal"},"url":"https://keycloak.example.com/auth"}` | Keycloak settings |
| keycloak.certificatesEndpoint | string | `"/protocol/openid-connect/certs"` | Path suffix for JWKS endpoint |
| keycloak.client.id | string | `"bp-webservice-gateway"` | Keycloak client id used to request the client-credentials token |
| keycloak.client.secretKey | string | `"clientSecret"` | Key of the client secret in the secret |
| keycloak.client.secretName | string | `"keycloak-client-bp-webservice-gateway-secret"` | Secret holding the client credentials (keys: clientId optional, clientSecret) |
| keycloak.realms.admin | string | `"admin"` | Admin realm name |
| keycloak.realms.citizen | string | `"citizen-portal"` | Citizen realm name |
| keycloak.realms.officer | string | `"officer-portal"` | Officer realm name |
| keycloak.url | string | `"https://keycloak.example.com/auth"` | Keycloak base URL |
| lifecycleHooks | object | `{}` | Pod lifecycle hooks |
| logLevel | string | `"info"` | Log level (mapped to Spring logging.level.root) |
| nameOverride | string | `""` | Override the chart name |
| nodeSelector | object | `{}` | Node selector for pod scheduling |
| otelExporter.endpoint | string | `"http://jaeger-collector.opentelemetry-operator:4318/v1/traces"` |  |
| podAnnotations | object | `{}` | Extra annotations added to pods |
| podSecurityContext | object | `{}` | Pod-level security context |
| replicas | int | `1` | Number of pod replicas |
| s3.certSecretKey | string | `""` | Secret key name for S3 TLS CA certificate |
| s3.certSecretName | string | `""` | Secret name containing S3 TLS CA certificate |
| s3.host | string | `""` | S3/MinIO hostname |
| s3.transportProtocol | string | `"http"` | Transport protocol for S3 connection ("http" or "https") |
| schedulerName | string | `""` | Custom scheduler name (empty = default scheduler) |
| service.port | int | `8080` | Service port |
| service.type | string | `"ClusterIP"` | Service type |
| serviceAccount.create | bool | `true` | Create a dedicated service account |
| serviceAccount.name | string | `""` | Service account name override (generated from fullname when empty) |
| serviceMonitor.enabled | bool | `false` | Enable Prometheus ServiceMonitor |
| serviceMonitor.interval | string | `"15s"` | Prometheus scrape interval |
| serviceMonitor.scrapePath | string | `"/actuator/prometheus"` | Actuator metrics endpoint path |
| storage.ceph.bucketName | string | `"form-data-bucket"` | Ceph/MinIO bucket name |
| storage.ceph.secretName | string | `"form-data-ceph-bucket"` | Kubernetes secret name for Ceph credentials |
| storage.formData.type | string | `"ceph"` | Form-data storage backend: "ceph" (MinIO/S3-compatible) or "redis" |
| terminationGracePeriodSeconds | int | `30` | Termination grace period in seconds |
| tolerations | list | `[]` | Pod tolerations |
