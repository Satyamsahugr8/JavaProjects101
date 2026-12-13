import java.io.*;
import java.net.*;

public class ChatClient {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 9000;

        try (Socket socket = new Socket(host, port);
             BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader console = new BufferedReader(new InputStreamReader(System.in))) {

            // Reader thread: print whatever the server sends.
            Thread reader = new Thread(() -> {
                try {
                    String line;
                    while ((line = serverIn.readLine()) != null) System.out.println(line);
                } catch (IOException ignored) {}
            });
            reader.setDaemon(true);
            reader.start();

            System.out.println("Connected to " + host + ":" + port + ". Type messages, Ctrl+D to quit.");
            String input;
            while ((input = console.readLine()) != null) serverOut.println(input);
        }
    }
}
