import os
import uuid
from locust import HttpUser, between, task


AUTH_HOST = os.getenv("AUTH_HOST", "http://localhost:8180")
GATEWAY_HOST = os.getenv("GATEWAY_HOST", "http://localhost:8087")
FORM_HOST = os.getenv("FORM_HOST", "http://localhost:8086")
PROMOTION_HOST = os.getenv("PROMOTION_HOST", "http://localhost:8088")
AUTH_USERNAME = os.getenv("AUTH_USERNAME", "super_admin")
AUTH_PASSWORD = os.getenv("AUTH_PASSWORD", "password")
ENABLE_AUTH_LOGIN = os.getenv("ENABLE_AUTH_LOGIN", "0") == "1"


class AuthUser(HttpUser):
    host = AUTH_HOST
    wait_time = between(1, 3)

    @task(3)
    def login(self):
        if not ENABLE_AUTH_LOGIN:
            return
        payload = {
            "username": AUTH_USERNAME,
            "password": AUTH_PASSWORD,
        }
        self.client.post("/api/v1/auth/login", json=payload, name="auth_login")


class GatewayUser(HttpUser):
    host = GATEWAY_HOST
    wait_time = between(1, 2)

    @task(2)
    def validate_gate(self):
        payload = {"token": "load-test-token"}
        self.client.post("/api/v1/gate/validate", json=payload, name="gateway_validate")


class FormUser(HttpUser):
    host = FORM_HOST
    wait_time = between(1, 3)

    @task(2)
    def submit_survey(self):
        payload = {
            "anonymousId": str(uuid.uuid4()),
            "responses": {},
            "hasFever": False,
            "hasCough": False,
        }
        self.client.post("/api/v1/surveys", json=payload, name="form_submit_survey")


class PromotionUser(HttpUser):
    host = PROMOTION_HOST
    wait_time = between(1, 2)

    @task(1)
    def health_stats(self):
        self.client.get("/api/v1/health-status/stats", name="promotion_health_stats")
