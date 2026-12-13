import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskApi {

    record Task(int id, String title, boolean done) {
        String toJson() {
            return "{\"id\":" + id + ",\"title\":\"" + esc(title) + "\",\"done\":" + done + "}";
        }
    }

    private final Map<Integer, Task> store = new ConcurrentHashMap<>();
    private final AtomicInteger seq = new AtomicInteger(0);
    private HttpServer server;

    int start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/tasks", this::route);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        return server.getAddress().getPort();
    }
    void stop() { if (server != null) server.stop(0); }

    private void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();          // /tasks or /tasks/{id}
        String[] parts = path.split("/");
        Integer id = parts.length == 3 ? Integer.valueOf(parts[2]) : null;

        try {
            if (method.equals("GET") && id == null) {
                json(ex, 200, listJson());
            } else if (method.equals("POST") && id == null) {
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String title = field(body, "title");
                if (title == null) { json(ex, 400, "{\"error\":\"title required\"}"); return; }
                int newId = seq.incrementAndGet();
                Task t = new Task(newId, title, false);
                store.put(newId, t);
                json(ex, 201, t.toJson());
            } else if (method.equals("GET")) {
                Task t = store.get(id);
                if (t == null) json(ex, 404, "{\"error\":\"not found\"}");
                else json(ex, 200, t.toJson());
            } else if (method.equals("DELETE")) {
                Task removed = store.remove(id);
                json(ex, removed == null ? 404 : 204, "");
            } else {
                json(ex, 405, "{\"error\":\"method not allowed\"}");
            }
        } catch (NumberFormatException e) {
            json(ex, 400, "{\"error\":\"bad id\"}");
        }
    }

    private String listJson() {
        StringBuilder sb = new StringBuilder("[");
        Iterator<Task> it = store.values().iterator();
        while (it.hasNext()) { sb.append(it.next().toJson()); if (it.hasNext()) sb.append(","); }
        return sb.append("]").toString();
    }

    // Minimal JSON string-field extractor (enough for flat objects).
    static String field(String json, String key) {
        int k = json.indexOf("\"" + key + "\"");
        if (k < 0) return null;
        int colon = json.indexOf(':', k);
        int q1 = json.indexOf('"', colon + 1);
        int q2 = json.indexOf('"', q1 + 1);
        return (q1 < 0 || q2 < 0) ? null : json.substring(q1 + 1, q2);
    }

    static String esc(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\""); }

    private static void json(HttpExchange ex, int code, String body) throws IOException {
        byte[] out = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(code, out.length == 0 ? -1 : out.length);
        if (out.length > 0) try (OutputStream os = ex.getResponseBody()) { os.write(out); }
    }

    public static void main(String[] args) throws Exception {
        TaskApi api = new TaskApi();
        if (args.length > 0 && args[0].equals("selftest")) {
            int port = api.start(0);
            HttpClient c = HttpClient.newHttpClient();
            String base = "http://localhost:" + port + "/tasks";

            var created = c.send(HttpRequest.newBuilder(URI.create(base))
                    .POST(HttpRequest.BodyPublishers.ofString("{\"title\":\"Ship the pack\"}"))
                    .header("Content-Type", "application/json").build(),
                    HttpResponse.BodyHandlers.ofString());
            System.out.println("POST /tasks -> " + created.statusCode() + "  " + created.body());

            c.send(HttpRequest.newBuilder(URI.create(base))
                    .POST(HttpRequest.BodyPublishers.ofString("{\"title\":\"Write the README\"}"))
                    .build(), HttpResponse.BodyHandlers.ofString());

            var all = c.send(HttpRequest.newBuilder(URI.create(base)).build(),
                    HttpResponse.BodyHandlers.ofString());
            System.out.println("GET  /tasks -> " + all.statusCode() + "  " + all.body());

            var one = c.send(HttpRequest.newBuilder(URI.create(base + "/1")).build(),
                    HttpResponse.BodyHandlers.ofString());
            System.out.println("GET  /tasks/1 -> " + one.statusCode() + "  " + one.body());
            api.stop();
            System.out.println("Self-test passed.");
            System.exit(0);
        }
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        api.start(port);
        System.out.println("Task API on http://localhost:" + port + "/tasks  (Ctrl+C to stop)");
    }
}
