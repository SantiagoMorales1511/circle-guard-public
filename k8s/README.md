# CircleGuard Kubernetes Local

## Aplicar manifiestos base
```bash
kubectl apply -f k8s/
kubectl apply -f k8s/infra/
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/infra/postgres-init-job.yaml
kubectl wait --for=condition=complete --timeout=120s job/postgres-init-databases -n circleguard
kubectl apply -f k8s/deployments/
kubectl apply -f k8s/services/
```

## Verificar estado
```bash
kubectl get pods -n circleguard
kubectl get svc -n circleguard
```

## Aplicar a stage local
```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -n circleguard-stage -f k8s/infra/
kubectl apply -n circleguard-stage -f k8s/configmap.yaml
kubectl apply -n circleguard-stage -f k8s/secret.yaml
kubectl apply -n circleguard-stage -f k8s/infra/postgres-init-job.yaml
kubectl wait --for=condition=complete --timeout=120s job/postgres-init-databases -n circleguard-stage
kubectl apply -n circleguard-stage -f k8s/deployments/
kubectl apply -n circleguard-stage -f k8s/services/
kubectl get pods -n circleguard-stage
kubectl get svc -n circleguard-stage
```
