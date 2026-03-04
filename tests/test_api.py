from fastapi.testclient import TestClient

from src.main import app


client = TestClient(app)


def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"


def test_chat_endpoint():
    response = client.post("/chat", json={"question": "¿Qué enseña la Biblia sobre el perdón?"})
    assert response.status_code == 200
    payload = response.json()
    assert "answer" in payload
    assert payload["references"]


def test_compare_endpoint():
    response = client.post("/comparar", json={"verse": "Juan 3:16"})
    assert response.status_code == 200
    payload = response.json()
    assert payload["verse"] == "Juan 3:16"
    assert "TNM" in payload["versions"]
