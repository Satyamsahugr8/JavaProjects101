import java.io.PrintStream;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Reads a web server access log and answers the questions you actually ask of one:
 * how much traffic, how much of it failed, which pages are busiest, who is hitting
 * the site, and when.
 *
 * The file is streamed line by line, so a log of any size can be analysed without
 * loading it into memory.
 */
public class LogAnalyzer {

    // IP - - [17/Jul/2026:10:00:01 +0000] "GET /path HTTP/1.1" 200 1024
    private static final Pattern LINE = Pattern.compile(
        "^(\\S+) \\S+ \\S+ \\[([^\\]]+)\\] \"(\\S+) (\\S+)[^\"]*\" (\\d{3}) (\\S+)");

    /** Everything the report needs, gathered in one pass. */
    public record Stats(int lines, int parsed, int skipped, int errors, long bytes,
                        Map<String, Integer> statusClasses, Map<String, Integer> paths,
                        Map<String, Integer> clients, Map<String, Integer> hours) {

        public double errorRate() {
            return parsed == 0 ? 0 : Math.round(errors * 1000.0 / parsed) / 10.0;
        }
    }

    // --- the engine -------------------------------------------------------

    public static Stats analyse(Stream<String> lines, int minStatus) {
        int total = 0, parsed = 0, skipped = 0, errors = 0;
        long bytes = 0;
        Map<String, Integer> statusClasses = new TreeMap<>();
        Map<String, Integer> paths = new HashMap<>();
        Map<String, Integer> clients = new HashMap<>();
        Map<String, Integer> hours = new TreeMap<>();

        for (String line : (Iterable<String>) lines::iterator) {
            total++;
            Matcher match = LINE.matcher(line);
            if (!match.find()) { skipped++; continue; }

            int status = Integer.parseInt(match.group(5));
            if (status < minStatus) continue;

            parsed++;
            String client = match.group(1);
            String stamp = match.group(2);
            String path = match.group(4);

            statusClasses.merge((status / 100) + "xx", 1, Integer::sum);
            paths.merge(path, 1, Integer::sum);
            clients.merge(client, 1, Integer::sum);
            hours.merge(hourOf(stamp), 1, Integer::sum);
            if (status >= 400) errors++;

            String size = match.group(6);
            if (!size.equals("-")) {
                try { bytes += Long.parseLong(size); } catch (NumberFormatException ignored) { }
            }
        }
        return new Stats(total, parsed, skipped, errors, bytes,
                statusClasses, paths, clients, hours);
    }

    /** Pulls the hour out of 17/Jul/2026:10:00:01 +0000 without parsing the whole date. */
    private static String hourOf(String stamp) {
        int colon = stamp.indexOf(':');
        return colon >= 0 && stamp.length() >= colon + 3
                ? stamp.substring(colon + 1, colon + 3) + ":00"
                : "unknown";
    }

    public static List<Map.Entry<String, Integer>> top(Map<String, Integer> counts, int n) {
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(n).collect(Collectors.toList());
    }

    // --- the command line -------------------------------------------------

    public static void main(String[] args) {
        try {
            System.exit(run(args));
        } catch (Cli.UsageException e) {
            System.err.println("Error: " + e.getMessage());
            System.err.println();
            usage(System.err);
            System.exit(2);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(3);
        }
    }

    static int run(String[] args) throws Exception {
        Cli cli = new Cli(args, Set.of("top", "min-status", "fail-over"));
        if (cli.wantsHelp()) { usage(System.out); return 0; }
        if (cli.count() == 0) return demo();
        cli.rejectUnknown(Set.of("json"));

        if (cli.count() > 1)
            throw new Cli.UsageException("Give one log file, not " + cli.count() + ".");
        Path log = Path.of(cli.arg(0));
        if (!Files.isRegularFile(log)) {
            System.err.println("Error: no such file: " + log);
            return 3;
        }

        int topN = cli.intOption("top", 5);
        int minStatus = cli.intOption("min-status", 0);
        double failOver = Double.parseDouble(cli.option("fail-over", "-1"));

        Stats stats;
        try (Stream<String> lines = Files.lines(log)) {
            stats = analyse(lines, minStatus);
        }

        if (cli.has("json")) printJson(stats, topN);
        else printReport(stats, topN, log);

        if (failOver >= 0 && stats.errorRate() > failOver) {
            System.err.printf("Error rate %.1f%% is above the %.1f%% threshold.%n",
                    stats.errorRate(), failOver);
            return 1;
        }
        return 0;
    }

    private static void printReport(Stats stats, int topN, Path log) {
        System.out.println("Log file       : " + log);
        System.out.printf("Lines read     : %,d   (%,d parsed, %,d not in the expected format)%n",
                stats.lines(), stats.parsed(), stats.skipped());
        System.out.println("Status classes : " + stats.statusClasses());
        System.out.printf("Error rate     : %.1f%%%n", stats.errorRate());
        System.out.printf("Bytes served   : %,d%n", stats.bytes());

        System.out.println();
        System.out.println("Busiest paths:");
        top(stats.paths(), topN).forEach(e ->
                System.out.printf("   %-28s %,d%n", e.getKey(), e.getValue()));

        System.out.println("Busiest clients:");
        top(stats.clients(), topN).forEach(e ->
                System.out.printf("   %-28s %,d%n", e.getKey(), e.getValue()));

        System.out.println("Busiest hours:");
        top(stats.hours(), topN).forEach(e ->
                System.out.printf("   %-28s %,d%n", e.getKey(), e.getValue()));
    }

    /** A hand-written JSON writer - no library needed for something this small. */
    private static void printJson(Stats stats, int topN) {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"lines\": ").append(stats.lines()).append(",\n");
        json.append("  \"parsed\": ").append(stats.parsed()).append(",\n");
        json.append("  \"skipped\": ").append(stats.skipped()).append(",\n");
        json.append("  \"errors\": ").append(stats.errors()).append(",\n");
        json.append("  \"errorRate\": ").append(stats.errorRate()).append(",\n");
        json.append("  \"bytes\": ").append(stats.bytes()).append(",\n");
        appendMap(json, "statusClasses", stats.statusClasses().entrySet(), true);
        appendMap(json, "topPaths", top(stats.paths(), topN), true);
        appendMap(json, "topClients", top(stats.clients(), topN), true);
        appendMap(json, "topHours", top(stats.hours(), topN), false);
        json.append("}");
        System.out.println(json);
    }

    private static void appendMap(StringBuilder json, String name,
                                  Collection<Map.Entry<String, Integer>> entries, boolean comma) {
        json.append("  \"").append(name).append("\": {");
        boolean first = true;
        for (Map.Entry<String, Integer> e : entries) {
            if (!first) json.append(",");
            json.append("\n    \"").append(escape(e.getKey())).append("\": ").append(e.getValue());
            first = false;
        }
        json.append(first ? "}" : "\n  }").append(comma ? ",\n" : "\n");
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    static void usage(PrintStream to) {
        to.println("Web log analyzer - traffic, errors and busiest pages from an access log.");
        to.println();
        to.println("Usage:");
        to.println("  java LogAnalyzer <access.log> [options]");
        to.println("  java LogAnalyzer --help");
        to.println("  java LogAnalyzer                     run a self-contained demonstration");
        to.println();
        to.println("Options:");
        to.println("  --top <n>           how many entries in each ranking (default 5)");
        to.println("  --min-status <n>    only count requests with a status of at least n");
        to.println("  --fail-over <pct>   exit 1 if the error rate is above this percentage");
        to.println("  --json              print the summary as JSON instead of a report");
        to.println();
        to.println("Exit codes: 0 fine, 1 the error rate broke the threshold, 2 wrong usage,");
        to.println("3 could not be done.");
        to.println();
        to.println("With --fail-over the tool can guard a deployment:");
        to.println("  java LogAnalyzer access.log --min-status 400 --fail-over 5 || alert");
    }

    /** Runs with no arguments: analyses a small built-in sample log. */
    private static int demo() {
        List<String> sample = List.of(
            "10.0.0.1 - - [17/Jul/2026:10:00:01 +0000] \"GET /index.html HTTP/1.1\" 200 1024",
            "10.0.0.2 - - [17/Jul/2026:10:00:02 +0000] \"GET /api/tasks HTTP/1.1\" 200 512",
            "10.0.0.1 - - [17/Jul/2026:10:03:03 +0000] \"GET /index.html HTTP/1.1\" 200 1024",
            "10.0.0.3 - - [17/Jul/2026:11:00:04 +0000] \"POST /api/tasks HTTP/1.1\" 201 64",
            "10.0.0.2 - - [17/Jul/2026:11:00:05 +0000] \"GET /missing HTTP/1.1\" 404 128",
            "10.0.0.4 - - [17/Jul/2026:11:30:06 +0000] \"GET /api/tasks HTTP/1.1\" 500 256",
            "10.0.0.1 - - [17/Jul/2026:12:00:07 +0000] \"GET /style.css HTTP/1.1\" 200 2048",
            "10.0.0.2 - - [17/Jul/2026:12:00:08 +0000] \"GET /api/tasks HTTP/1.1\" 200 512",
            "10.0.0.1 - - [17/Jul/2026:12:10:09 +0000] \"GET /index.html HTTP/1.1\" 200 1024",
            "10.0.0.5 - - [17/Jul/2026:12:20:10 +0000] \"GET /missing HTTP/1.1\" 404 -",
            "this line is not in the common log format at all");

        System.out.println("Analysing a built-in sample of 11 lines (one of them malformed).");
        System.out.println();
        Stats stats = analyse(sample.stream(), 0);
        printReport(stats, 3, Path.of("(sample)"));
        System.out.println();
        System.out.println("Run with --help to analyse a log file of your own.");
        return 0;
    }
}
