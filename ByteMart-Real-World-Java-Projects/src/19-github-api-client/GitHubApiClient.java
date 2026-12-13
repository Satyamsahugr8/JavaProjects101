import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;

public class GitHubApiClient {

    // --- a tiny JSON parser: returns Map, List, String, Double, Boolean or null ---
    static final class Json {
        private final String s;
        private int i;
        private Json(String s) { this.s = s; }

        static Object parse(String s) { return new Json(s).value(); }

        private Object value() {
            ws();
            char c = s.charAt(i);
            return switch (c) {
                case '{' -> object();
                case '[' -> array();
                case '"' -> string();
                case 't' -> { i += 4; yield Boolean.TRUE; }
                case 'f' -> { i += 5; yield Boolean.FALSE; }
                case 'n' -> { i += 4; yield null; }
                default  -> number();
            };
        }

        private Map<String, Object> object() {
            Map<String, Object> m = new LinkedHashMap<>();
            i++; ws();
            if (s.charAt(i) == '}') { i++; return m; }
            while (true) {
                ws();
                String key = string();
                ws(); i++;                       // skip ':'
                m.put(key, value());
                ws();
                if (s.charAt(i++) == '}') break; // consumed ',' or '}'
            }
            return m;
        }

        private List<Object> array() {
            List<Object> a = new ArrayList<>();
            i++; ws();
            if (s.charAt(i) == ']') { i++; return a; }
            while (true) {
                a.add(value());
                ws();
                if (s.charAt(i++) == ']') break; // consumed ',' or ']'
            }
            return a;
        }

        private String string() {
            StringBuilder sb = new StringBuilder();
            i++;                                 // opening quote
            while (true) {
                char c = s.charAt(i++);
                if (c == '"') break;
                if (c == '\\') {
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n' -> sb.append('\n');
                        case 't' -> sb.append('\t');
                        case 'r' -> sb.append('\r');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case '/' -> sb.append('/');
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case 'u' -> { sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                        default  -> sb.append(e);
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        private Double number() {
            int start = i;
            while (i < s.length() && "-+.eE0123456789".indexOf(s.charAt(i)) >= 0) i++;
            return Double.parseDouble(s.substring(start, i));
        }

        private void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }
    }

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15)).build();

    private static HttpResponse<String> get(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", "ByteMart-Java-Client")
                .header("Accept", "application/vnd.github+json")
                .timeout(Duration.ofSeconds(20))
                .build();
        return CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        String user = args.length > 0 ? args[0] : "torvalds";
        System.out.println("Fetching github.com/" + user + " ...\n");

        HttpResponse<String> profileResp = get("https://api.github.com/users/" + user);
        if (profileResp.statusCode() != 200) {
            System.out.println("Profile request returned HTTP " + profileResp.statusCode()
                    + " (GitHub may be rate-limiting unauthenticated calls).");
            return;
        }
        Map<String, Object> profile = (Map<String, Object>) Json.parse(profileResp.body());
        System.out.println("Login        : " + profile.get("login"));
        System.out.println("Name         : " + profile.get("name"));
        System.out.println("Public repos : " + ((Double) profile.get("public_repos")).intValue());
        System.out.println("Followers    : " + ((Double) profile.get("followers")).intValue());

        HttpResponse<String> repoResp = get("https://api.github.com/users/" + user + "/repos?per_page=100");
        if (repoResp.statusCode() != 200) return;
        List<Object> repos = (List<Object>) Json.parse(repoResp.body());

        repos.sort((a, b) -> {
            double sa = (Double) ((Map<String, Object>) a).getOrDefault("stargazers_count", 0.0);
            double sb = (Double) ((Map<String, Object>) b).getOrDefault("stargazers_count", 0.0);
            return Double.compare(sb, sa);
        });

        System.out.println("\nTop repositories by stars:");
        int shown = 0;
        for (Object o : repos) {
            Map<String, Object> repo = (Map<String, Object>) o;
            int stars = ((Double) repo.getOrDefault("stargazers_count", 0.0)).intValue();
            Object lang = repo.get("language");
            System.out.printf("   %-24s %,8d stars   %s%n", repo.get("name"), stars, lang == null ? "-" : lang);
            if (++shown == 5) break;
        }
    }
}
