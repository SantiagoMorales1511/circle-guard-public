# Taller 2: Pruebas y Lanzamiento (CircleGuard)

## 1) Microservicios cubiertos
- `circleguard-auth-service`
- `circleguard-identity-service`
- `circleguard-form-service`
- `circleguard-promotion-service`
- `circleguard-notification-service`
- `circleguard-gateway-service`

## 2) Tipos de pruebas implementadas
- Unitarias por servicio (`test`).
- Integracion por servicio (`integrationTest`).
- End-to-end por servicio (`e2eTest`).
- Docker/Testcontainers para promotion (`dockerTest`).
- Performance smoke con Locust (`performance/locust/locustfile.py`).

## 3) Validacion Gradle (comandos oficiales del taller)
```bash
./gradlew \
  :services:circleguard-auth-service:test \
  :services:circleguard-identity-service:test \
  :services:circleguard-form-service:test \
  :services:circleguard-promotion-service:test \
  :services:circleguard-notification-service:test \
  :services:circleguard-gateway-service:test
```

```bash
./gradlew \
  :services:circleguard-auth-service:integrationTest \
  :services:circleguard-identity-service:integrationTest \
  :services:circleguard-form-service:integrationTest \
  :services:circleguard-promotion-service:integrationTest \
  :services:circleguard-notification-service:integrationTest
```

```bash
./gradlew \
  :services:circleguard-auth-service:e2eTest \
  :services:circleguard-identity-service:e2eTest \
  :services:circleguard-form-service:e2eTest \
  :services:circleguard-promotion-service:e2eTest \
  :services:circleguard-gateway-service:e2eTest
```

```bash
./gradlew :services:circleguard-promotion-service:dockerTest --rerun-tasks
```

## 4) Docker Compose (infra + 6 servicios)
```bash
docker compose -f docker-compose.services.yml build
docker compose -f docker-compose.services.yml up -d
docker compose -f docker-compose.services.yml ps
```

## 5) Kubernetes (local docker-desktop)
```bash
kubectl config use-context docker-desktop
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/infra/
kubectl apply -f k8s/deployments/
kubectl apply -f k8s/services/
kubectl get pods -n circleguard
kubectl get svc -n circleguard
```

### Inicializacion de bases en Kubernetes (requerido)
Se agrega un Job para crear las bases `circleguard_auth`, `circleguard_identity`, `circleguard_form`, `circleguard_promotion`, `circleguard_notification`:

```bash
kubectl apply -f k8s/infra/postgres-init-job.yaml
kubectl wait --for=condition=complete --timeout=120s job/postgres-init-databases -n circleguard
kubectl logs job/postgres-init-databases -n circleguard
```

## 6) Locust/performance
### Ejecucion en localhost (compose)
```bash
python3 -m locust -f performance/locust/locustfile.py --headless --users 20 --spawn-rate 5 --run-time 90s
```

### Ejecucion contra Kubernetes (ClusterIP por port-forward)
```bash
kubectl port-forward -n circleguard svc/circleguard-auth-service 8180:8180
kubectl port-forward -n circleguard svc/circleguard-gateway-service 8087:8087
kubectl port-forward -n circleguard svc/circleguard-form-service 8086:8086
kubectl port-forward -n circleguard svc/circleguard-promotion-service 8088:8088
```

Luego ejecutar Locust en otra terminal:
```bash
python3 -m locust -f performance/locust/locustfile.py --headless --users 20 --spawn-rate 5 --run-time 90s
```

## 7) Pipelines Jenkins dev/stage/master
- `pipelines/Jenkinsfile.dev`
  - checkout, validacion de entorno, build, unit tests, integration tests, docker build, `docker compose up -d`.
- `pipelines/Jenkinsfile.stage`
  - build, unit+integration, docker build, deploy a `circleguard-stage` (con reemplazo de namespace), smoke con `kubectl rollout status`.
- `pipelines/Jenkinsfile.master`
  - build, unit, integration, e2e, docker build, deploy a `circleguard` (solo main/master), Locust smoke, generacion automatica de `RELEASE_NOTES.md`.

## 8) Release notes
- Archivo: `RELEASE_NOTES.md`
- Script: `scripts/generate-release-notes.sh`
- Generacion manual:
```bash
./scripts/generate-release-notes.sh RELEASE_NOTES.md
```

## 9) Evidencias recomendadas (capturas)
1. `docker compose -f docker-compose.services.yml ps` con los servicios en `Up`.
2. `kubectl get pods -n circleguard` con apps e infra en `Running`.
3. `kubectl get svc -n circleguard`.
4. Salida final de cada bloque Gradle (`BUILD SUCCESSFUL`).
5. Salida final de `dockerTest` (`BUILD SUCCESSFUL`).
6. Salida final de Locust headless con `# fails 0(0.00%)` para endpoints activos.
7. `RELEASE_NOTES.md` generado.
8. Consola Jenkins (dev/stage/master) con etapas en verde.

## 10) Limitaciones conocidas
- El endpoint `POST /api/v1/auth/login` puede fallar en entornos distribuidos por dependencia interna de mapeo de identidad no configurable externamente; por eso `performance/locust/locustfile.py` deja el login desactivado por defecto (`ENABLE_AUTH_LOGIN=0`) y carga endpoints operativos (`form`, `gateway`, `promotion`) con error rate bajo o cero.
- En Kubernetes, si no se ejecuta `k8s/infra/postgres-init-job.yaml`, varios servicios pueden quedar en `CrashLoopBackOff` por bases no creadas.
