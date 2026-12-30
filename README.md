# Kata 5 · Balanceo de carga con NGINX y Consul

Repartir peticiones entre réplicas descubiertas dinámicamente con Consul y NGINX.

## Objetivo

- Configurar al menos dos upstreams dinámicos en NGINX, cada uno con una ruta pública distinta.
- Arrancar al menos dos réplicas por upstream.
- Registrar cada réplica en Consul con identificador único, dirección y puerto accesibles y comprobación HTTP `/health`.
- Descubrir las réplicas sanas mediante DNS SRV de Consul.
- Identificar la réplica que responde, por ejemplo con la cabecera `X-Node`.
- Incluir un cliente o script que haga varias peticiones por cada ruta pública.
- Actualizar los destinos cuando cambien las réplicas sanas sin editar la configuración ni recargar NGINX.

## Entorno previsto

Java 17 para el servicio, Docker Compose para el despliegue, NGINX open source 1.27.3 o posterior y Consul para el registro y descubrimiento de réplicas.

## Estado

Proyecto base en `develop` para preparar la kata. La base actual todavía es un chat con sockets, así que hay que rehacerla casi entera como despliegue con NGINX y Consul antes de mis repeticiones personales. Aún faltan esas repeticiones, el vídeo y la verificación final desde una clonación limpia antes de pasar a `main`.

## Verificación

Pendiente para la versión oficial: varias peticiones a cada ruta, respuesta de al menos dos réplicas del grupo correcto, baja de una réplica sin perder la ruta y alta de una réplica nueva recibiendo peticiones con NGINX en marcha. La base anterior se probó con JDK 17 ejecutando `mvn clean test` y `mvn exec:java`.

## Vídeo

Pendiente de grabar y enlazar.
