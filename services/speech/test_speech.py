import pytest
from fastapi.testclient import TestClient
from main import app, generate_pcm_wav, parse_student_voice_command

client = TestClient(app)

def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "ok"
    assert data["targetRole"] == "student_exclusive"
    assert "stt" in data["capabilities"]
    assert "tts" in data["capabilities"]
    assert "voice_commands" in data["capabilities"]

def test_root():
    response = client.get("/")
    assert response.status_code == 200
    assert "EquiLearn" in response.json()["message"]

def test_synthesize():
    response = client.post("/synthesize", json={
        "text": "Hello EquiLearn student, welcome to your study dashboard.",
        "rate": 1.2,
        "pitch": 0.0
    })
    assert response.status_code == 200
    data = response.json()
    assert data["success"] is True
    assert data["charCount"] > 0
    assert data["audioFormat"] == "audio/wav"
    assert len(data["audioBase64"]) > 50

def test_synthesize_empty_fails():
    response = client.post("/synthesize", json={"text": "   "})
    assert response.status_code == 400

def test_transcribe_fallback():
    response = client.post("/transcribe", json={"audioBase64": "", "language": "en"})
    assert response.status_code == 200
    data = response.json()
    assert data["success"] is True
    assert "assignments" in data["text"]

def test_transcribe_with_audio():
    wav_bytes = generate_pcm_wav("test", duration_sec=0.5)
    import base64
    b64 = base64.b64encode(wav_bytes).decode("ascii")
    response = client.post("/transcribe", json={"audioBase64": b64, "language": "en"})
    assert response.status_code == 200
    data = response.json()
    assert data["success"] is True
    assert len(data["text"]) > 0

def test_transcribe_file():
    wav_bytes = generate_pcm_wav("test file", duration_sec=0.5)
    files = {"file": ("audio.wav", wav_bytes, "audio/wav")}
    response = client.post("/transcribe/file", files=files)
    assert response.status_code == 200
    data = response.json()
    assert data["success"] is True
    assert len(data["text"]) > 0

def test_command_navigation():
    response = client.post("/command", json={"transcript": "go to assignments", "context": "student_dashboard"})
    assert response.status_code == 200
    data = response.json()
    assert data["action"] == "switch_tab"
    assert data["target"] == "assignments"

    response = client.post("/command", json={"transcript": "open focus mode", "context": "student_dashboard"})
    assert response.status_code == 200
    data = response.json()
    assert data["target"] == "focus"

    response = client.post("/command", json={"transcript": "show flashcards", "context": "student_dashboard"})
    assert response.status_code == 200
    data = response.json()
    assert data["target"] == "flashcards"

def test_command_timer():
    response = client.post("/command", json={"transcript": "start timer"})
    assert response.status_code == 200
    assert response.json()["action"] == "timer_start"

    response = client.post("/command", json={"transcript": "pause focus"})
    assert response.status_code == 200
    assert response.json()["action"] == "timer_pause"

    response = client.post("/command", json={"transcript": "set timer to 35 minutes"})
    assert response.status_code == 200
    assert response.json()["action"] == "timer_set"
    assert response.json()["parameters"]["minutes"] == 35

def test_command_flashcards():
    response = client.post("/command", json={"transcript": "flip card"})
    assert response.status_code == 200
    assert response.json()["action"] == "card_flip"

    response = client.post("/command", json={"transcript": "next card"})
    assert response.status_code == 200
    assert response.json()["action"] == "card_next"

    response = client.post("/command", json={"transcript": "mark mastered"})
    assert response.status_code == 200
    assert response.json()["action"] == "card_master"

def test_command_auth_page():
    response = client.post("/command", json={"transcript": "i am a student", "context": "auth_page"})
    assert response.status_code == 200
    assert response.json()["target"] == "student"

    response = client.post("/command", json={"transcript": "my email is alex at test dot com", "context": "auth_page"})
    assert response.status_code == 200
    assert response.json()["parameters"]["value"] == "alex@test.com"

    response = client.post("/command", json={"transcript": "security question", "context": "auth_page"})
    assert response.status_code == 200
    assert response.json()["action"] == "select_student_mode"
    assert response.json()["target"] == "question"
