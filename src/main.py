from fastapi import FastAPI

from src.schemas import (
    ChatRequest,
    ChatResponse,
    CompareRequest,
    CompareResponse,
    DailyResponse,
    StudyRequest,
    StudyResponse,
    TopicResult,
)
from src.services.bible_service import (
    answer_question,
    compare_verse,
    daily_mode,
    find_topic,
    study_assistant,
)

app = FastAPI(title="Perspicacia JW API", version="0.1.0")


@app.get("/health")
def health() -> dict:
    return {"status": "ok"}


@app.post("/chat", response_model=ChatResponse)
def chat(payload: ChatRequest) -> ChatResponse:
    data = answer_question(payload.question)
    return ChatResponse(**data)


@app.get("/temas", response_model=TopicResult)
def temas(topic: str) -> TopicResult:
    data = find_topic(topic)
    return TopicResult(**data)


@app.post("/comparar", response_model=CompareResponse)
def comparar(payload: CompareRequest) -> CompareResponse:
    data = compare_verse(payload.verse)
    return CompareResponse(**data)


@app.get("/diario", response_model=DailyResponse)
def diario() -> DailyResponse:
    return DailyResponse(**daily_mode())


@app.post("/estudio", response_model=StudyResponse)
def estudio(payload: StudyRequest) -> StudyResponse:
    return StudyResponse(**study_assistant(payload.assignment))
