package software.ulpgc.katas;

public class Main {
    public static void main(String[] args) throws Exception {
        var service = new ChatService(new MemoryRooms());
        int httpPort = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        int socketPort = args.length > 1 ? Integer.parseInt(args[1]) : 9090;
        var http = new ChatHttp(service).start(httpPort);
        var socket = new ChatSocket(service, socketPort);
        socket.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            http.stop(0);
            try { socket.close(); } catch (java.io.IOException e) { System.err.println(e.getMessage()); }
        }));
        System.out.printf("HTTP http://127.0.0.1:%d/rooms | TCP 127.0.0.1:%d%n", httpPort, socketPort);
    }
}
