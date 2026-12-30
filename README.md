# Kata 5 · Chat con sockets

Crear y listar salas por HTTP e intercambiar mensajes por TCP.

## Entorno

JDK 17 y Maven 3.9 o compatible. Abre `pom.xml` en IntelliJ IDEA y selecciona JDK 17.

## Compilar y ejecutar

```powershell
mvn clean test
mvn exec:java
```

La clase de entrada es `software.ulpgc.katas.Main`.

## Ejecución
Inicia el servidor con `mvn exec:java`. HTTP escucha en 127.0.0.1:8080 y TCP en 127.0.0.1:9090.
Los puertos se pueden cambiar con `mvn exec:java -Dexec.args="8081 9091"`.
POST /rooms recibe JSON `{"name":"Sala"}` y devuelve la sala con su id. GET /rooms lista las salas.
Por ejemplo, en PowerShell usa `Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8080/rooms -ContentType application/json -Body '{"name":"Sala"}'`.
En dos terminales ejecuta `mvn exec:java -Dexec.mainClass=software.ulpgc.katas.ChatClient -Dexec.args="<id> Ana"` y lo mismo con Luis.
Escribe un mensaje y pulsa Intro. El cliente envía JOIN id usuario y después MSG texto.
Los mensajes se difunden a la sala. ERROR indica una sala inexistente, un usuario vacío o un mensaje inválido.
Las salas se guardan en memoria y se pierden al reiniciar.

## Estructura

- `src/main/java` contiene `ChatClient`, `ChatHttp`, `ChatService`, `ChatSocket`, `Main`, `MemoryRooms`, `Participant`, `Room`, `RoomRepository`.
- `src/main/resources` contiene los datos de ejemplo cuando se necesitan.
- `src/test/java` contiene las pruebas JUnit.

## Repeticiones

`repeticiones/01` y `repeticiones/02` son proyectos Maven independientes.
La versión final está en la raíz. Las variantes se prepararon con asistencia.
Para verificar una variante, entra en su carpeta y ejecuta `mvn clean test`.

## Verificación

La versión raíz pasó 3 pruebas con JDK 17. También se verificaron las dos variantes.

## Vídeo

Pendiente de grabar y enlazar un vídeo propio de hasta 7 minutos.
