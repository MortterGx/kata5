# Kata 5 · Balanceo de carga dinámico con NGINX y Consul

Despliegue con NGINX open source `1.27.3` y Consul `1.19` para enrutar dos rutas públicas a dos upstreams dinámicos con descubrimiento por DNS SRV, sin editar la configuración ni recargar NGINX al detener o incorporar réplicas.

## Correspondencia de rutas, upstreams y Consul

| Ruta pública (NGINX `:8080`) | Upstream NGINX | Servicio en Consul | Réplicas iniciales |
|---|---|---|---|
| `GET /api/v1/books` | `catalog_v1` | `catalog-v1` | `catalog-v1-a`, `catalog-v1-b` |
| `GET /api/v2/books` | `catalog_v2` | `catalog-v2` | `catalog-v2-a`, `catalog-v2-b` |

Cada réplica expone:

- `GET /health` (chequeo HTTP en Consul cada `5s`).
- `GET /api/v1/books` o `GET /api/v2/books`.
- Cabecera `X-Node` con el identificador único de la réplica.

## Entorno y versiones

- Servicio Java: **JDK 17** (`ms-17`), sin dependencias de runtime (`com.sun.net.httpserver.HttpServer`).
- Pruebas unitarias: `org.junit.jupiter:junit-jupiter:5.11.4`.
- Contenedores: Docker Compose, `hashicorp/consul:1.19` (HTTP `:8500`, DNS `:8600/udp`), `nginx:1.27.3-alpine` (`:8080`).

## Compilar y probar el servicio Java

```powershell
mvn clean test
```

## Arrancar y verificar el despliegue (requiere Docker Desktop)

1. Levantar todo el entorno:

```powershell
docker compose up --build -d
```

2. Comprobar el reparto inicial entre réplicas:

```powershell
.\scripts\verify.ps1
```

3. Simular la **baja** de una réplica (esperar ~8 s a que Consul y la caché DNS de `2s` actualicen):

```powershell
docker compose stop catalog-v1-b
.\scripts\verify.ps1
```

4. Incorporar una **nueva réplica** sin recargar NGINX (esperar ~8 s):

```powershell
docker run -d --name catalog-v1-c --network kata5_kata5 `
  -e SERVICE_NAME=catalog-v1 -e API_VERSION=v1 -e NODE_ID=catalog-v1-c `
  -e ADVERTISE_HOST=catalog-v1-c -e PORT=8081 -e CONSUL_URL=http://consul:8500 `
  kata5-catalog-v1-a
.\scripts\verify.ps1
```

## Estructura

- `src/main/java/software/ulpgc/katas/CatalogService.java` — servidor HTTP con `/health`, `/api/v{1,2}/books` y `X-Node`.
- `src/main/java/software/ulpgc/katas/ConsulRegistrar.java` — registro y baja vía API HTTP de Consul.
- `src/main/java/software/ulpgc/katas/Main.java` — configuración por variables de entorno y hook de apagado.
- `src/test/java/software/ulpgc/katas/CatalogServiceTest.java` — pruebas unitarias del servicio HTTP.
- `nginx/nginx.conf` — `resolver consul:8600 valid=2s`, `zone` y `server ... service=... resolve`.
- `Dockerfile` y `docker-compose.yml` — empaquetado y topología de red compartida.
- `scripts/verify.ps1` y `scripts/verify.sh` — verificación del reparto por `X-Node`.

## Verificación

- **Verificado localmente:** pruebas unitarias del servicio HTTP (`mvn clean test` con `ms-17`).
- **Pendiente (requiere Docker/NGINX/Consul no instalados en este equipo):** `docker compose up --build -d`, reparto real, baja y alta dinámica de réplicas.

## Repeticiones

- Pendiente registrar las tres repeticiones personales en sesiones separadas.

## Vídeo

- Pendiente de grabar y enlazar (máximo 7 minutos).
