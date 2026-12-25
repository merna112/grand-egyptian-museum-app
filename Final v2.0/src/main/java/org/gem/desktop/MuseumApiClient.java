package org.gem.desktop;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Shared Java HTTP client for the Spring Boot service. The desktop never opens JDBC connections. */
public final class MuseumApiClient {
    private static final MuseumApiClient INSTANCE = new MuseumApiClient();
    private final String baseUrl;
    private final HttpClient http;
    private final ObjectMapper json = new ObjectMapper().findAndRegisterModules();
    private volatile String bearerToken;

    private MuseumApiClient() {
        baseUrl = trimTrailingSlash(System.getenv().getOrDefault("GEM_API_URL", "http://localhost:8081"));
        http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    public static MuseumApiClient getInstance() { return INSTANCE; }
    public boolean isAuthenticated() { return bearerToken != null; }
    public String baseUrl() { return baseUrl; }

    public AuthResponse login(String username, String password) throws IOException, InterruptedException, ApiException {
        String body = request("POST", "/api/auth/login", Map.of("username", username, "password", password), false);
        AuthResponse response = json.readValue(body, AuthResponse.class);
        bearerToken = response.token();
        return response;
    }

    public void register(String username, String password, String nationality, String gender)
            throws IOException, InterruptedException, ApiException {
        request("POST", "/api/auth/register", Map.of("username", username, "password", password,
                "nationality", nationality, "gender", gender), false);
    }

    public VisitorGuide visitorGuide() throws IOException, InterruptedException, ApiException {
        return json.readValue(request("GET", "/api/museum/visitor-guide", null, false), VisitorGuide.class);
    }

    public List<Experience> experiences() throws IOException, InterruptedException, ApiException {
        return json.readValue(request("GET", "/api/museum/experiences", null, false), new TypeReference<>() { });
    }

    public List<ChatMessage> messages(String room, long afterId) throws IOException, InterruptedException, ApiException {
        return json.readValue(request("GET", "/api/chat/" + room + "?after=" + afterId, null, true), new TypeReference<>() { });
    }

    public ChatMessage sendMessage(String room, String message) throws IOException, InterruptedException, ApiException {
        return json.readValue(request("POST", "/api/chat/" + room, Map.of("message", message), true), ChatMessage.class);
    }

    public void logout() { bearerToken = null; }

    private String request(String method, String path, Object body, boolean requiresAuth)
            throws IOException, InterruptedException, ApiException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(12)).header("Accept", "application/json");
        if (body != null) builder.header("Content-Type", "application/json");
        if (requiresAuth && bearerToken != null) builder.header("Authorization", "Bearer " + bearerToken);
        HttpRequest.BodyPublisher publisher = body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body));
        HttpResponse<String> response = http.send(builder.method(method, publisher).build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) throw new ApiException(response.statusCode(), extractError(response.body(), response.statusCode()));
        return response.body();
    }

    private String extractError(String body, int status) {
        try {
            var node = json.readTree(body);
            if (node.hasNonNull("detail")) return node.get("detail").asText();
            if (node.hasNonNull("message")) return node.get("message").asText();
            if (node.hasNonNull("title")) return node.get("title").asText();
        } catch (Exception ignored) { }
        return "The museum service returned HTTP " + status + ".";
    }

    private String trimTrailingSlash(String value) {
        String result = value.trim();
        while (result.endsWith("/")) result = result.substring(0, result.length() - 1);
        return result;
    }

    public record AuthResponse(String token, String tokenType, long expiresInSeconds,
                               String username, String nationality, String gender) { }
    public record VisitorGuide(String name, String location, String description, String officialWebsite) { }
    public record Experience(String title, String description, String officialUrl) { }
    public record ChatMessage(long id, String room, String username, String message, String createdAt) { }

    public static final class ApiException extends IOException {
        private final int statusCode;
        public ApiException(int statusCode, String message) { super(message); this.statusCode = statusCode; }
        public int statusCode() { return statusCode; }
    }
}
