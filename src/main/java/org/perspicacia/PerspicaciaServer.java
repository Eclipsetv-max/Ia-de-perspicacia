package org.perspicacia;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PerspicaciaServer {
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", new StaticHandler());

        server.createContext("/api/health", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendMethodNotAllowed(exchange);
                return;
            }
            sendJson(exchange, 200, "{\"status\":\"ok\"}");
        });

        server.createContext("/api/chat", exchange -> {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendMethodNotAllowed(exchange);
                return;
            }

            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String question = extractJsonField(body, "question");
            if (question == null || question.isBlank()) {
                sendJson(exchange, 400, "{\"error\":\"El campo question es obligatorio\"}");
                return;
            }

            Answer answer = KnowledgeBase.answer(question);
            sendJson(exchange, 200, answer.toJson());
        });

        server.createContext("/api/temas", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendMethodNotAllowed(exchange);
                return;
            }

            String topic = getQueryParam(exchange.getRequestURI().getQuery(), "topic");
            if (topic == null || topic.isBlank()) {
                sendJson(exchange, 400, "{\"error\":\"Debe enviar ?topic=...\"}");
                return;
            }

            String response = KnowledgeBase.topicToJson(topic);
            sendJson(exchange, 200, response);
        });

        server.createContext("/api/comparar", exchange -> {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendMethodNotAllowed(exchange);
                return;
            }
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String verse = extractJsonField(body, "verse");
            if (verse == null || verse.isBlank()) {
                sendJson(exchange, 400, "{\"error\":\"El campo verse es obligatorio\"}");
                return;
            }

            String tnm = "Versículo no disponible en la muestra.";
            String rvr = "Versículo no disponible en la muestra.";
            if ("Juan 3:16".equalsIgnoreCase(verse.trim())) {
                tnm = "Porque Dios amó tanto al mundo que dio a su Hijo unigénito...";
                rvr = "Porque de tal manera amó Dios al mundo, que ha dado a su Hijo unigénito...";
            }

            String response = "{" +
                    "\"verse\":\"" + escapeJson(verse) + "\"," +
                    "\"versions\":{" +
                    "\"TNM\":\"" + escapeJson(tnm) + "\"," +
                    "\"Reina-Valera 1960\":\"" + escapeJson(rvr) + "\"" +
                    "}" +
                    "}";
            sendJson(exchange, 200, response);
        });

        server.createContext("/api/diario", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendMethodNotAllowed(exchange);
                return;
            }

            String response = "{" +
                    "\"daily_text\":\"Proverbios 3:5, 6 — confía en Jehová con todo tu corazón.\"," +
                    "\"weekly_study\":\"Repaso de puntos clave de la reunión de entre semana.\"," +
                    "\"suggested_reading\":[\"Perspicacia: entrada 'Sabiduría'\",\"Santiago capítulo 1\"]" +
                    "}";
            sendJson(exchange, 200, response);
        });

        server.createContext("/api/estudio", exchange -> {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendMethodNotAllowed(exchange);
                return;
            }
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String assignment = extractJsonField(body, "assignment");
            if (assignment == null || assignment.isBlank()) {
                sendJson(exchange, 400, "{\"error\":\"El campo assignment es obligatorio\"}");
                return;
            }

            Answer answer = KnowledgeBase.answer(assignment);
            String response = "{" +
                    "\"assignment\":\"" + escapeJson(assignment) + "\"," +
                    "\"ideas\":[" +
                    "\"Inicia con una pregunta que conecte con la vida diaria.\"," +
                    "\"Usa un versículo principal y dos complementarios.\"," +
                    "\"Concluye con una aplicación concreta para esta semana.\"" +
                    "]," +
                    "\"base_answer\":" + answer.toJson() +
                    "}";
            sendJson(exchange, 200, response);
        });

        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("Perspicacia JW ejecutándose en http://localhost:" + PORT);
    }

    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendMethodNotAllowed(exchange);
                return;
            }

            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            Path file = Path.of("src/main/resources/static" + path).normalize();
            if (!Files.exists(file) || Files.isDirectory(file)) {
                sendJson(exchange, 404, "{\"error\":\"No encontrado\"}");
                return;
            }

            byte[] bytes = Files.readAllBytes(file);
            Headers headers = exchange.getResponseHeaders();
            headers.add("Content-Type", contentType(file.toString()));
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    static class Reference {
        final String source;
        final String citation;
        final String note;

        Reference(String source, String citation, String note) {
            this.source = source;
            this.citation = citation;
            this.note = note;
        }

        String toJson() {
            return "{" +
                    "\"source\":\"" + escapeJson(source) + "\"," +
                    "\"citation\":\"" + escapeJson(citation) + "\"," +
                    "\"note\":\"" + escapeJson(note) + "\"" +
                    "}";
        }
    }

    static class Entry {
        final String topic;
        final List<String> keywords;
        final String summary;
        final List<Reference> references;

        Entry(String topic, List<String> keywords, String summary, List<Reference> references) {
            this.topic = topic;
            this.keywords = keywords;
            this.summary = summary;
            this.references = references;
        }
    }

    static class Answer {
        final String answer;
        final List<Reference> references;

        Answer(String answer, List<Reference> references) {
            this.answer = answer;
            this.references = references;
        }

        String toJson() {
            StringBuilder refs = new StringBuilder("[");
            for (int i = 0; i < references.size(); i++) {
                refs.append(references.get(i).toJson());
                if (i < references.size() - 1) refs.append(",");
            }
            refs.append("]");

            return "{" +
                    "\"answer\":\"" + escapeJson(answer) + "\"," +
                    "\"references\":" + refs +
                    "}";
        }
    }

    static class KnowledgeBase {
        private static final List<Entry> ENTRIES = List.of(
                new Entry(
                        "Perdón",
                        Arrays.asList("perdon", "perdón", "ofensa", "rencor", "reconciliar"),
                        "El perdón cristiano no minimiza la falta, pero busca restaurar la paz cuando hay arrepentimiento y misericordia.",
                        List.of(
                                new Reference("TNM", "Mateo 6:14, 15", "Jehová espera que perdonemos para recibir su perdón."),
                                new Reference("Perspicacia", "Perdón", "Perdonar puede implicar cancelar la deuda moral al arrepentido."),
                                new Reference("La Atalaya", "w21.10 párrs. 8-10", "El perdón protege la unidad de la congregación.")
                        )
                ),
                new Entry(
                        "Reino de Dios",
                        Arrays.asList("reino", "gobierno", "jesus rey", "mesias", "mesiánico"),
                        "El Reino de Dios es un gobierno real en manos de Cristo que santifica el nombre de Jehová y trae justicia.",
                        List.of(
                                new Reference("TNM", "Mateo 6:9, 10", "Jesús enseñó a orar por la venida del Reino."),
                                new Reference("Perspicacia", "Reino de Dios", "Es un gobierno celestial con autoridad legítima sobre la humanidad."),
                                new Reference("Daniel", "Daniel 2:44", "El Reino no será pasado a ningún otro pueblo.")
                        )
                ),
                new Entry(
                        "Espíritu santo",
                        Arrays.asList("espiritu santo", "espíritu santo", "fuerza activa", "espiritu"),
                        "El espíritu santo es la fuerza activa de Jehová; él la usa para guiar, fortalecer y cumplir su voluntad.",
                        List.of(
                                new Reference("TNM", "Hechos 1:8", "Los discípulos recibirían poder mediante espíritu santo."),
                                new Reference("Perspicacia", "Espíritu", "Describe la acción de la fuerza activa de Dios."),
                                new Reference("La Atalaya", "w19.11 párr. 14", "Pedir espíritu santo ayuda a cultivar cualidades cristianas.")
                        )
                )
        );

        static Answer answer(String question) {
            String normalized = normalize(question);
            List<ScoredEntry> scored = new ArrayList<>();

            for (Entry entry : ENTRIES) {
                int score = 0;
                for (String keyword : entry.keywords) {
                    String token = normalize(keyword);
                    if (normalized.contains(token)) {
                        score += token.length();
                    }
                }
                if (score > 0) {
                    scored.add(new ScoredEntry(entry, score));
                }
            }

            scored.sort(Comparator.comparingInt((ScoredEntry s) -> s.score).reversed());

            if (scored.isEmpty()) {
                return new Answer(
                        "Aún no tengo suficiente contenido para ese tema en la base Perspicacia JW local. Prueba con: perdón, Reino de Dios o espíritu santo.",
                        List.of(new Reference("Perspicacia", "Guía de estudio", "Amplía la base con más entradas doctrinales para mejorar cobertura."))
                );
            }

            Entry best = scored.get(0).entry;
            String response = "Según Perspicacia JW sobre '" + best.topic + "': " + best.summary;
            return new Answer(response, best.references);
        }

        static String topicToJson(String topic) {
            Answer answer = answer(topic);
            String highlights = "[\"" + escapeJson(answer.answer) + "\"]";
            StringBuilder refs = new StringBuilder("[");
            for (int i = 0; i < answer.references.size(); i++) {
                refs.append(answer.references.get(i).toJson());
                if (i < answer.references.size() - 1) refs.append(",");
            }
            refs.append("]");

            return "{" +
                    "\"topic\":\"" + escapeJson(topic) + "\"," +
                    "\"highlights\":" + highlights + "," +
                    "\"references\":" + refs +
                    "}";
        }

        private static String normalize(String text) {
            return text.toLowerCase(Locale.ROOT)
                    .replace("á", "a")
                    .replace("é", "e")
                    .replace("í", "i")
                    .replace("ó", "o")
                    .replace("ú", "u");
        }
    }

    static class ScoredEntry {
        final Entry entry;
        final int score;

        ScoredEntry(Entry entry, int score) {
            this.entry = entry;
            this.score = score;
        }
    }

    private static String contentType(String fileName) {
        if (fileName.endsWith(".html")) return "text/html; charset=utf-8";
        if (fileName.endsWith(".css")) return "text/css; charset=utf-8";
        if (fileName.endsWith(".js")) return "application/javascript; charset=utf-8";
        return "text/plain; charset=utf-8";
    }

    private static void sendMethodNotAllowed(HttpExchange exchange) throws IOException {
        sendJson(exchange, 405, "{\"error\":\"Método no permitido\"}");
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String payload) throws IOException {
        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        headers.add("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String extractJsonField(String json, String field) {
        String pattern = "\"" + Pattern.quote(field) + "\"\\s*:\\s*\"(.*?)\"";
        Matcher matcher = Pattern.compile(pattern).matcher(json);
        if (matcher.find()) {
            return matcher.group(1).replace("\\\"", "\"");
        }
        return null;
    }

    private static String getQueryParam(String query, String key) {
        if (query == null || query.isBlank()) {
            return null;
        }
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key)) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
