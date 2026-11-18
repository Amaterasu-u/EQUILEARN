"""
EquiLearn Speech Microservice
Provides decoupled Speech-to-Text (STT) and Text-to-Speech (TTS) pipelines.
"""

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from datetime import datetime, timezone
import time
import os

app = FastAPI(
    title="EquiLearn Speech Service",
    version="1.0.0",
    description="Decoupled assistive speech service for EquiLearn platform"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

start_time = time.time()

@app.get("/health")
def health_check():
    uptime = int(time.time() - start_time)
    return {
        "service": "equilearn-speech-service",
        "status": "ok",
        "version": "1.0.0",
        "uptimeSeconds": uptime,
        "timestamp": datetime.now(timezone.utc).isoformat()
    }

@app.get("/")
def root():
    return {"message": "EquiLearn Speech Service Operational", "docs": "/docs"}

if __name__ == "__main__":
    import uvicorn
    port = int(os.environ.get("PORT", 8000))
    host = os.environ.get("HOST", "0.0.0.0")
    uvicorn.run("main:app", host=host, port=port, reload=True)
