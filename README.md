# Perspicacia JW

Prototipo con **frontend en HTML** y **backend en Java** para consultas bíblicas guiadas.

## Qué incluye

- Interfaz web simple en HTML/CSS/JS: `src/main/resources/static/index.html`.
- API HTTP en Java puro (`HttpServer`) en: `src/main/java/org/perspicacia/PerspicaciaServer.java`.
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

## Nota

Las respuestas y referencias incluidas son de ejemplo para el MVP y deben conectarse a fuentes reales autorizadas en una siguiente fase.
