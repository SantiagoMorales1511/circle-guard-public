# CircleGuard Locust

## Requisitos
```bash
python3 -m venv .venv
source .venv/bin/activate
pip install locust
```

## Ejecución con interfaz web
```bash
locust -f performance/locust/locustfile.py
```

## Ejecución headless para pipeline
```bash
locust -f performance/locust/locustfile.py \
  --headless \
  --users 40 \
  --spawn-rate 10 \
  --run-time 2m \
  --host http://localhost:8180
```

## Hosts por servicio
```bash
AUTH_HOST=http://localhost:8180 \
GATEWAY_HOST=http://localhost:8087 \
FORM_HOST=http://localhost:8086 \
PROMOTION_HOST=http://localhost:8088 \
locust -f performance/locust/locustfile.py --headless --users 20 --spawn-rate 5 --run-time 90s
```
