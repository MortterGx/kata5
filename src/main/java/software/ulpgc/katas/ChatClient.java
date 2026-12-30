package software.ulpgc.katas;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatClient {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) { System.err.println("Uso: ChatClient <sala> <usuario> [puerto]"); return; }
        try (var socket = new Socket("127.0.0.1", args.length > 2 ? Integer.parseInt(args[2]) : 9090);
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             var out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             var console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            out.println("JOIN " + args[0] + " " + args[1]);
            Thread reader = new Thread(() -> in.lines().forEach(System.out::println));
            reader.setDaemon(true);
            reader.start();
            String line;
            while ((line = console.readLine()) != null) out.println("MSG " + line);
        }
    }
}
