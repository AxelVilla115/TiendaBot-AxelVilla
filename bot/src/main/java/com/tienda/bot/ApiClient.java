package com.tienda.bot;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

/** Cliente HTTP hacia el servicio principal (el bot SOLO le habla a este servicio). */
public class ApiClient {
    public record Resp(int status, String body) {}

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final String base;
    private final String basicHeader;

    public ApiClient(String baseUrl, String usuarioPassword) {
        this.base = baseUrl.replaceAll("/+$", "");
        this.basicHeader = "Basic " + Base64.getEncoder().encodeToString(usuarioPassword.getBytes(StandardCharsets.UTF_8));
    }

    public Resp get(String path) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + path))
                .timeout(Duration.ofSeconds(20)).GET().build();
        return send(req);
    }

    public Resp post(String path, String json) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + path))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header("Authorization", basicHeader)
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();
        return send(req);
    }

    private Resp send(HttpRequest req) throws IOException, InterruptedException {
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        return new Resp(res.statusCode(), res.body());
    }
}
