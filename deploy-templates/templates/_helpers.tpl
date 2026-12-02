{{/*
Expand the name of the chart.
*/}}
{{- define "bp-webservice-gateway.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Create a default fully qualified app name.
*/}}
{{- define "bp-webservice-gateway.fullname" -}}
{{- if .Values.fullnameOverride }}
{{- .Values.fullnameOverride | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- $name := default .Chart.Name .Values.nameOverride }}
{{- if contains $name .Release.Name }}
{{- .Release.Name | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- printf "%s-%s" .Release.Name $name | trunc 63 | trimSuffix "-" }}
{{- end }}
{{- end }}
{{- end }}

{{/*
Hostname: <fullname>-<namespace>.<dnsWildcard>
*/}}
{{- define "bp-webservice-gateway.hostname" -}}
{{- printf "%s-%s.%s" (include "bp-webservice-gateway.fullname" .) .Release.Namespace .Values.dnsWildcard }}
{{- end }}

{{/*
Create chart label.
*/}}
{{- define "bp-webservice-gateway.chart" -}}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Common labels.
*/}}
{{- define "bp-webservice-gateway.labels" -}}
helm.sh/chart: {{ include "bp-webservice-gateway.chart" . }}
{{ include "bp-webservice-gateway.selectorLabels" . }}
{{- if .Chart.AppVersion }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
{{- end }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end }}

{{/*
Selector labels.
*/}}
{{- define "bp-webservice-gateway.selectorLabels" -}}
app.kubernetes.io/name: {{ include "bp-webservice-gateway.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end }}

{{/*
Service account name.
*/}}
{{- define "bp-webservice-gateway.serviceAccountName" -}}
{{- if .Values.serviceAccount.create }}
{{- default (include "bp-webservice-gateway.fullname" .) .Values.serviceAccount.name }}
{{- else }}
{{- default "default" .Values.serviceAccount.name }}
{{- end }}
{{- end }}

{{/*
Istio proxy resource annotations.
*/}}
{{- define "bp-webservice-gateway.istioResources" -}}
{{- if .Values.istio.sidecar.requestsLimitsEnabled }}
{{- with .Values.istio.sidecar.resources.limits }}
sidecar.istio.io/proxyCPULimit: {{ .cpu | default "" | quote }}
sidecar.istio.io/proxyMemoryLimit: {{ .memory | default "" | quote }}
{{- end }}
{{- with .Values.istio.sidecar.resources.requests }}
sidecar.istio.io/proxyCPU: {{ .cpu | default "" | quote }}
sidecar.istio.io/proxyMemory: {{ .memory | default "" | quote }}
{{- end }}
{{- else }}
inject.istio.io/templates: "sidecar,emptyRequestsLimits"
{{- end }}
{{- end }}

{{/*
Keycloak URL prefix: <keycloak.url>/realms/<namespace>
*/}}
{{- define "keycloak.urlPrefix" -}}
{{- printf "%s/realms/%s" .Values.keycloak.url .Release.Namespace }}
{{- end }}

{{/*
Keycloak issuer — officer realm
*/}}
{{- define "issuer.officer" -}}
{{- printf "%s-%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.officer }}
{{- end }}

{{/*
Keycloak JWKS URI — officer realm
*/}}
{{- define "jwksUri.officer" -}}
{{- printf "%s-%s%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.officer .Values.keycloak.certificatesEndpoint }}
{{- end }}

{{/*
Keycloak issuer — citizen realm
*/}}
{{- define "issuer.citizen" -}}
{{- printf "%s-%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.citizen }}
{{- end }}

{{/*
Keycloak JWKS URI — citizen realm
*/}}
{{- define "jwksUri.citizen" -}}
{{- printf "%s-%s%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.citizen .Values.keycloak.certificatesEndpoint }}
{{- end }}
