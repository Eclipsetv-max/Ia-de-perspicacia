package org.perspicacia;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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

            String answer;
            if (question.toLowerCase(Locale.ROOT).contains("perd")) {
                answer = "La Biblia enseña que el perdón es esencial para mantener una buena relación con Jehová y con los demás.";
            } else {
                answer = "Pregunta recibida. Amplía la base doctrinal para obtener una respuesta más precisa.";
            }

            String response = "{" +
                    "\"answer\":\"" + escapeJson(answer) + "\"," +
                    "\"references\":[" +
                    "{\"source\":\"TNM\",\"citation\":\"Mateo 6:14, 15\",\"note\":\"Jehová espera que perdonemos para poder recibir su perdón.\"}," +
                    "{\"source\":\"Perspicacia\",\"citation\":\"Perdón\",\"note\":\"El perdón bíblico implica cancelar deuda moral tras arrepentimiento genuino.\"}" +
                    "]" +
                    "}";
            sendJson(exchange, 200, response);
        });
        server.createContext("/api/temas", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendMethodNotAllowed(exchange);
                return;
            }
            String query = exchange.getRequestURI().getQuery();
            String topic = getQueryParam(query, "topic");
            if (topic == null || topic.isBlank()) {
                sendJson(exchange, 400, "{\"error\":\"Debe enviar ?topic=...\"}");
                return;
            }

            String highlights;
            if (topic.toLowerCase(Locale.ROOT).contains("perdon")) {
                highlights = "[\"El perdón imita la misericordia de Jehová.\",\"Promueve la unidad cristiana.\"]";
            } else {
                highlights = "[\"Tema no indexado todavía en esta versión inicial.\"]";
            }

            String response = "{" +
                    "\"topic\":\"" + escapeJson(topic) + "\"," +
                    "\"highlights\":" + highlights + "," +
                    "\"references\":[{" +
                    "\"source\":\"TNM\",\"citation\":\"Santiago 1:19, 20\",\"note\":\"Escuchar antes de hablar ayuda a mantener la paz.\"" +
                    "}]" +
                    "}";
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

            String response = "{" +
                    "\"assignment\":\"" + escapeJson(assignment) + "\"," +
                    "\"ideas\":[" +
                    "\"Inicia con una pregunta que conecte con la vida diaria.\"," +
                    "\"Usa un versículo principal y dos complementarios.\"," +
                    "\"Termina con una aplicación práctica para la congregación.\"" +
                    "]," +
                    "\"references\":[{" +
                    "\"source\":\"La Atalaya\",\"citation\":\"w21.10 párrs. 8-10\",\"note\":\"Perdonar contribuye a la paz congregacional y familiar.\"" +
                    "}]" +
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
                return kv[1].replace("+", " ");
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
