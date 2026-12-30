package software.ulpgc.katas;

public class Main {
    public static void main(String[] args) throws Exception {
        String serviceName = env("SERVICE_NAME", "catalog-v1");
        String version = env("API_VERSION", "v1");
        String nodeId = env("NODE_ID", serviceName + "-local");
        String advertiseHost = env("ADVERTISE_HOST", "127.0.0.1");
        int port = Integer.parseInt(env("PORT", "8081"));
        String consulUrl = System.getenv("CONSUL_URL");

        CatalogService service = new CatalogService(serviceName, nodeId, version, port);
        service.start();
        System.out.println("Servicio " + serviceName + " (" + nodeId + ") escuchando en :" + port + service.apiPath());

        if (consulUrl != null && !consulUrl.isBlank()) {
            ConsulRegistrar registrar = new ConsulRegistrar(consulUrl);
            registerWithRetry(registrar, serviceName, nodeId, advertiseHost, port);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                registrar.deregister(nodeId);
                service.stop();
            }));
        }
    }

    private static void registerWithRetry(
            ConsulRegistrar registrar, String serviceName, String nodeId, String host, int port) throws InterruptedException {
        for (int attempt = 1; attempt <= 15; attempt++) {
            try {
                registrar.register(serviceName, nodeId, host, port);
                System.out.println("Registrado en Consul: id=" + nodeId + " service=" + serviceName);
                return;
            } catch (Exception e) {
                System.err.println("Reintento Consul " + attempt + "/15: " + e.getMessage());
                Thread.sleep(1000);
            }
        }
        throw new IllegalStateException("No fue posible registrar el servicio en Consul tras 15 intentos");
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value;
    }
}
