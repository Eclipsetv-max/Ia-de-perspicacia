from src.data.sample_data import SAMPLE_REFERENCES, TOPIC_MAP, VERSE_COMPARISON


def answer_question(question: str) -> dict:
    question_lower = question.lower()
    if "perd" in question_lower:
        return {
            "answer": (
                "La Biblia enseña que el perdón es esencial para mantener una buena relación "
                "con Jehová y con los demás. Incluye misericordia, arrepentimiento y cambio real."
            ),
            "references": SAMPLE_REFERENCES,
        }

    return {
        "answer": (
            "Pregunta recibida. En este MVP se requiere ampliar la base doctrinal para "
            "respuestas de mayor precisión temática."
        ),
        "references": SAMPLE_REFERENCES[:1],
    }


def find_topic(topic: str) -> dict:
    key = topic.strip().lower()
    data = TOPIC_MAP.get(key)
    if data:
        return {"topic": topic, "highlights": data["highlights"], "references": data["refs"]}

    return {
        "topic": topic,
        "highlights": ["Tema no indexado todavía en la base de conocimiento del MVP."],
        "references": SAMPLE_REFERENCES[:1],
    }


def compare_verse(verse: str) -> dict:
    versions = VERSE_COMPARISON.get(verse, {})
    if not versions:
        versions = {
            "TNM": "Versículo no disponible en la muestra.",
            "Reina-Valera 1960": "Versículo no disponible en la muestra.",
        }

    return {"verse": verse, "versions": versions}


def daily_mode() -> dict:
    return {
        "daily_text": "Ejemplo: Proverbios 3:5, 6 — confía en Jehová con todo tu corazón.",
        "weekly_study": "Repaso de puntos clave de la reunión de entre semana.",
        "suggested_reading": ["Perspicacia: entrada 'Sabiduría'", "Santiago capítulo 1"],
    }


def study_assistant(assignment: str) -> dict:
    return {
        "assignment": assignment,
        "ideas": [
            "Inicia con una pregunta que conecte con la vida diaria.",
            "Usa un versículo principal y dos complementarios.",
            "Termina con una aplicación práctica para la congregación.",
        ],
        "references": SAMPLE_REFERENCES,
    }
