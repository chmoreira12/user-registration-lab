"""Exercita a API local e deixa uma conta fictícia para inspeção."""
import json
import os
import secrets
import time
from urllib.request import Request, urlopen
from uuid import uuid4

BASE = "http://127.0.0.1:" + os.getenv("SERVER_PORT", "8080") + "/api/v1"


NOTIFICATIONS = "http://127.0.0.1:" + os.getenv("NOTIFICATION_PORT", "8081") + "/api/v1"


if os.getenv("LAB_URL"):
    BASE = NOTIFICATIONS = os.environ["LAB_URL"].rstrip("/") + "/api/v1"


def call(method, path, data=None, token=None, expected=200, base=BASE):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    body = json.dumps(data).encode() if data is not None else None
    request = Request(base + path, data=body, headers=headers, method=method)
    with urlopen(request, timeout=10) as response:
        print(method, path, response.status)
        if response.status != expected:
            raise RuntimeError(f"Esperava HTTP {expected}")
        return json.load(response)


def main():
    credentials = {"email": f"{uuid4()}@example.com", "password": secrets.token_urlsafe(18)}
    created = call("POST", "/auth/register", dict(credentials, name="Ana"), expected=201)
    token = call("POST", "/auth/login", credentials)["accessToken"]
    before = call("GET", "/users/me", token=token)
    call("PATCH", "/users/me", {"name": "Lia"}, token)
    after = call("GET", "/users/me", token=token)
    if before["id"] != created["id"] or before["name"] != "Ana" or after != dict(before, name="Lia"):
        raise RuntimeError("O perfil retornado não corresponde ao cadastro e à edição.")
    for _ in range(30):
        notice = call("GET", "/notifications/me", token=token, base=NOTIFICATIONS)
        if notice["status"] == "PROCESSED" and notice["message"] == "Boas-vindas, Ana!":
            print("Cadastro, login, perfil e notificação confirmados.")
            return
        if notice["status"] != "PENDING":
            raise RuntimeError("Resultado inesperado no serviço de notificações")
        time.sleep(1)
    raise TimeoutError("Confira o broker, a outbox e o consumidor.")


if __name__ == "__main__":
    main()
