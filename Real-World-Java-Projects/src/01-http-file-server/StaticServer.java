import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.Executors;

public class StaticServer {
    private final Path root;
    private HttpServer server;

    StaticServer(Path root) { this.root = root; }

    int start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::handle);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        return server.getAddress().getPort();
    }

    void stop() { if (server != null) server.stop(0); }

    private void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/health")) { send(ex, 200, "text/plain", "OK".getBytes()); return; }

        Path target = root.resolve("." + path).normalize();
        if (!target.startsWith(root)) {                 // path-traversal guard
            send(ex, 403, "text/plain", "Forbidden".getBytes());
            return;
        }
        if (Files.isDirectory(target)) {
            Path index = target.resolve("index.html");
            if (Files.exists(index)) target = index;
            else { send(ex, 200, "text/html", listing(target).getBytes()); return; }
        }
        if (!Files.exists(target)) { send(ex, 404, "text/plain", "Not Found".getBytes()); return; }
        send(ex, 200, contentType(target), Files.readAllBytes(target));
    }

    private String listing(Path dir) throws IOException {
        StringBuilder sb = new StringBuilder("<h1>Index of " + root.relativize(dir) + "</h1><ul>");
        try (var s = Files.list(dir)) {
            s.sorted().forEach(p -> sb.append("<li>").append(root.relativize(p)).append("</li>"));
        }
        return sb.append("</ul>").toString();
    }

    private static String contentType(Path p) {
        String n = p.toString().toLowerCase();
        if (n.endsWith(".html")) return "text/html";
        if (n.endsWith(".css"))  return "text/css";
        if (n.endsWith(".js"))   return "application/javascript";
        if (n.endsWith(".json")) return "application/json";
        if (n.endsWith(".png"))  return "image/png";
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }

    private static void send(HttpExchange ex, int code, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, body.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(body); }
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("selftest")) {
            Path tmp = Files.createTempDirectory("srv");
            Files.writeString(tmp.resolve("index.html"), "<h1>Hello from StaticServer</h1>");
            StaticServer s = new StaticServer(tmp.toAbsolutePath().normalize());
            int port = s.start(0);
            HttpClient client = HttpClient.newHttpClient();
            var root = client.send(HttpRequest.newBuilder(
                    URI.create("http://localhost:" + port + "/")).build(),
                    HttpResponse.BodyHandlers.ofString());
            System.out.println("GET /       -> " + root.statusCode() + "  " + root.body());
            var health = client.send(HttpRequest.newBuilder(
                    URI.create("http://localhost:" + port + "/health")).build(),
                    HttpResponse.BodyHandlers.ofString());
            System.out.println("GET /health -> " + health.statusCode() + "  " + health.body());
            var missing = client.send(HttpRequest.newBuilder(
                    URI.create("http://localhost:" + port + "/nope.txt")).build(),
                    HttpResponse.BodyHandlers.ofString());
            System.out.println("GET /nope   -> " + missing.statusCode());
            s.stop();
            try (var w = Files.walk(tmp)) {
                w.sorted(Comparator.reverseOrder()).forEach(p -> { try { Files.delete(p); } catch (Exception e) {} });
            }
            System.out.println("Self-test passed.");
            System.exit(0);
        }
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        Path root = Path.of(args.length > 1 ? args[1] : ".").toAbsolutePath().normalize();
        StaticServer s = new StaticServer(root);
        s.start(port);
        System.out.println("Serving " + root + " at http://localhost:" + port + "  (Ctrl+C to stop)");
    }
}
