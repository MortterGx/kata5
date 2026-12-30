package software.ulpgc.katas;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class ConsulRegistrar {
    private final HttpClient client;
    private final String consulBaseUrl;

    public ConsulRegistrar(String consulBaseUrl) {
        this.consulBaseUrl = consulBaseUrl.endsWith("/")
                ? consulBaseUrl.substring(0, consulBaseUrl.length() - 1)
                : consulBaseUrl;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    public void register(String serviceName, String serviceId, String address, int port)
            throws IOException, InterruptedException {
        String healthUrl = "http://" + address + ":" + port + "/health";
        String body = """
                {
                  "ID": "%s",
                  "Name": "%s",
                  "Address": "%s",
                  "Port": %d,
                  "Check": {
                    "HTTP": "%s",
                    "Interval": "5s",
                    "Timeout": "2s",
                    "DeregisterCriticalServiceAfter": "15s"
                  }
                }
                """.formatted(serviceId, serviceName, address, port, healthUrl);

        HttpRequest request = HttpRequest.newBuilder(
                        URI.create(consulBaseUrl + "/v1/agent/service/register"))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("No se pudo registrar en Consul (" + response.statusCode() + "): " + response.body());
        }
    }

    public void deregister(String serviceId) {
        try {
            HttpRequest request = HttpRequest.newBuilder(
                            URI.create(consulBaseUrl + "/v1/agent/service/deregister/" + serviceId))
                    .timeout(Duration.ofSeconds(3))
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();
            client.send(request, HttpResponse.BodyHandlers.discarding());
        } catch (IOException | InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
