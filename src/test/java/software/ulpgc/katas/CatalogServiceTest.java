package software.ulpgc.katas;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CatalogServiceTest {
    private CatalogService service;

    @AfterEach
    void tearDown() {
        if (service != null) {
            service.stop();
        }
    }

    @Test
    void servesHealthAndApiWithNodeHeader() throws Exception {
        service = new CatalogService("catalog-v1", "catalog-v1-a", "v1", 0);
        service.start();
        String base = "http://127.0.0.1:" + service.port();
        var client = HttpClient.newHttpClient();

        var health = client.send(
                HttpRequest.newBuilder(URI.create(base + "/health")).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(200, health.statusCode());
        assertEquals("catalog-v1-a", health.headers().firstValue("X-Node").orElse(""));
        assertTrue(health.body().contains("\"status\":\"ok\""));

        var books = client.send(
                HttpRequest.newBuilder(URI.create(base + "/api/v1/books")).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(200, books.statusCode());
        assertEquals("catalog-v1-a", books.headers().firstValue("X-Node").orElse(""));
        assertTrue(books.body().contains("The Island"));

        var missing = client.send(
                HttpRequest.newBuilder(URI.create(base + "/unknown")).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(404, missing.statusCode());
    }

    @Test
    void servesV2EditionOnSeparateRoute() throws Exception {
        service = new CatalogService("catalog-v2", "catalog-v2-b", "v2", 0);
        service.start();
        String base = "http://127.0.0.1:" + service.port();
        var client = HttpClient.newHttpClient();

        var books = client.send(
                HttpRequest.newBuilder(URI.create(base + "/api/v2/books")).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(200, books.statusCode());
        assertEquals("catalog-v2-b", books.headers().firstValue("X-Node").orElse(""));
        assertTrue(books.body().contains("\"edition\":\"v2\""));
    }
}
