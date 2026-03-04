# Perspicacia JW

Prototipo con **frontend en HTML** y **backend en Java** para consultas bíblicas guiadas.

## Qué incluye

- Interfaz web simple en HTML/CSS/JS: `src/main/resources/static/index.html`.
- API HTTP en Java puro (`HttpServer`) en: `src/main/java/org/perspicacia/PerspicaciaServer.java`.
- Módulo de respuesta automática basado en una base local tipo Perspicacia JW (por temas y palabras clave).
- Endpoints disponibles:
  - `GET /api/health`
  - `POST /api/chat`
  - `GET /api/temas?topic=...`
  - `POST /api/comparar`
  - `GET /api/diario`
  - `POST /api/estudio`
- Servido estático de la interfaz en `/`.

## Ejecutar

Requiere JDK 17+.

```bash
mkdir -p out
javac -d out src/main/java/org/perspicacia/PerspicaciaServer.java
java -cp out org.perspicacia.PerspicaciaServer
```

Abrir: <http://localhost:8080>

## Cómo responde la IA en este MVP

El endpoint `/api/chat` busca coincidencias de la pregunta con temas doctrinales cargados localmente (por ejemplo: perdón, Reino de Dios, espíritu santo) y devuelve:

- una respuesta resumida del tema,
- referencias bíblicas/publicaciones asociadas,
- una salida de fallback si el tema todavía no está cargado.

## Nota

Las respuestas y referencias incluidas son de ejemplo para el MVP y deben ampliarse con contenido revisado y trazable en una siguiente fase.
