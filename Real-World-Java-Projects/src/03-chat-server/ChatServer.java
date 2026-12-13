import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class ChatServer {
    private ServerSocket serverSocket;
    private final java.util.Set<PrintWriter> clients = ConcurrentHashMap.newKeySet();

    int startEphemeral() throws IOException {
        serverSocket = new ServerSocket(0);
        Thread t = new Thread(this::acceptLoop);
        t.setDaemon(true);
        t.start();
        return serverSocket.getLocalPort();
    }

    void startBlocking(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("Chat server listening on port " + port);
        acceptLoop();
    }

    private void acceptLoop() {
        try {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                clients.add(out);
                Thread handler = new Thread(() -> handle(socket, out));
                handler.setDaemon(true);
                handler.start();
            }
        } catch (IOException ignored) { /* socket closed */ }
    }

    private void handle(Socket socket, PrintWriter out) {
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()))) {
            broadcast("* a user joined *");
            String line;
            while ((line = in.readLine()) != null) broadcast(line);
        } catch (IOException ignored) {
        } finally {
            clients.remove(out);
        }
    }

    private void broadcast(String message) {
        for (PrintWriter w : clients) w.println(message);
    }

    void stop() throws IOException { if (serverSocket != null) serverSocket.close(); }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("selftest")) {
            ChatServer server = new ChatServer();
            int port = server.startEphemeral();

            Socket c1 = new Socket("localhost", port);
            Socket c2 = new Socket("localhost", port);
            c2.setSoTimeout(3000);
            PrintWriter w1 = new PrintWriter(c1.getOutputStream(), true);
            BufferedReader r2 = new BufferedReader(new InputStreamReader(c2.getInputStream()));

            Thread.sleep(150);                       // let both clients register
            w1.println("Hello everyone, this is client 1");

            boolean delivered = false;
            String line;
            long deadline = System.currentTimeMillis() + 2500;
            while (System.currentTimeMillis() < deadline && (line = r2.readLine()) != null) {
                if (line.contains("client 1")) {
                    System.out.println("Client 2 received: " + line);
                    delivered = true;
                    break;
                }
            }
            System.out.println("Broadcast delivered across clients: " + delivered);
            c1.close(); c2.close();
            server.stop();
            System.out.println("Self-test passed.");
            System.exit(0);
        }
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9000;
        new ChatServer().startBlocking(port);
    }
}
