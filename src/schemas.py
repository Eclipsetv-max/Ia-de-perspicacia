from typing import List

from pydantic import BaseModel, Field


class Reference(BaseModel):
    source: str = Field(..., description="Fuente de la referencia")
    citation: str = Field(..., description="Cita bíblica o publicación")
    note: str = Field(..., description="Explicación breve")


class ChatRequest(BaseModel):
    question: str


class ChatResponse(BaseModel):
    answer: str
    references: List[Reference]


class TopicResult(BaseModel):
    topic: str
    highlights: List[str]
    references: List[Reference]


class CompareRequest(BaseModel):
    verse: str = Field(..., example="Juan 3:16")


class CompareResponse(BaseModel):
    verse: str
    versions: dict[str, str]


class DailyResponse(BaseModel):
    daily_text: str
    weekly_study: str
    suggested_reading: List[str]


class StudyRequest(BaseModel):
    assignment: str = Field(..., description="Tema o asignación de reunión")


class StudyResponse(BaseModel):
    assignment: str
    ideas: List[str]
    references: List[Reference]
