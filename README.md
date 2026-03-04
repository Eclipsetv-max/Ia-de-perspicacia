# Perspicacia JW

Asistente bíblico en español orientado al estudio de las Escrituras con enfoque doctrinal oficial de los Testigos de Jehová.

## Objetivo

Proveer una base técnica inicial para construir **Perspicacia JW**, una IA que:

- Responda preguntas bíblicas con citas claras y trazables.
- Organice estudio personal y preparación de reuniones.
- Use fuentes oficiales y públicas (JW.org, TNM, publicaciones de estudio).
- Mantenga un filtro doctrinal configurable para evitar respuestas fuera del enfoque definido.

## Alcance de este MVP

Este repositorio contiene un MVP backend con FastAPI que incluye:

1. **Chat bíblico** (`/chat`): responde de forma estructurada con versículos y referencias.
2. **Buscador temático** (`/temas`): devuelve resultados relacionados con un tema.
3. **Comparador de traducciones** (`/comparar`): compara un mismo versículo entre versiones.
4. **Modo diario** (`/diario`): estructura para texto diario y sugerencia de lectura.
5. **Asistente de estudio** (`/estudio`): genera ideas para comentarios o discursos.

> Nota: el contenido de respuestas en este MVP usa datos de ejemplo para demostrar la arquitectura.

## Estructura

- `src/main.py`: API principal.
- `src/schemas.py`: modelos Pydantic.
- `src/services/`: lógica de negocio modular.
- `src/data/sample_data.py`: datos semilla de ejemplo.
- `tests/`: pruebas básicas de endpoints.

## Ejecución

```bash
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn src.main:app --reload
```

Documentación Swagger:

- <http://127.0.0.1:8000/docs>

## Siguientes pasos recomendados

- Integrar índice real de publicaciones autorizadas y metadatos por fuente.
- Añadir capa de recuperación semántica (embeddings + reranking).
- Incorporar ingestión controlada de fuentes públicas y versionado de contenido.
- Agregar control de trazabilidad por respuesta (`source_id`, fecha, publicación, párrafo).
- Implementar un panel de revisión doctrinal antes de publicar respuestas.
