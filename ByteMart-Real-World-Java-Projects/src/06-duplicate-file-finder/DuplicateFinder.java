import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/**
 * Finds files whose contents are identical, anywhere under a folder.
 *
 * The order of work matters more than the hashing does: files are grouped by size
 * first, and only files that share a size are ever read. A file with a size nothing
 * else shares cannot possibly have a twin, so on a real folder most files are never
 * opened at all.
 */
public class DuplicateFinder {

    private static final int BUFFER = 64 * 1024;

    /** One set of files that are byte-for-byte identical. */
    public record Group(String hash, long size, List<Path> files) {
        public long wastedBytes() { return size * (files.size() - 1); }
    }

    /** The result of a scan, including how much reading was avoided. */
    public record Scan(List<Group> groups, int filesSeen, int filesHashed) {
        public long wastedBytes() {
            long total = 0;
            for (Group g : groups) total += g.wastedBytes();
            return total;
        }
    }

    // --- the engine -------------------------------------------------------

    public static Scan scan(Path root, long minSize) throws Exception {
        List<Path> files;
        try (var stream = Files.walk(root)) {
            files = stream.filter(Files::isRegularFile).toList();
        }

        Map<Long, List<Path>> bySize = new LinkedHashMap<>();
        for (Path file : files) {
            long size = Files.size(file);
            if (size < minSize) continue;
            bySize.computeIfAbsent(size, key -> new ArrayList<>()).add(file);
        }

        List<Group> groups = new ArrayList<>();
        int hashed = 0;
        for (Map.Entry<Long, List<Path>> candidates : bySize.entrySet()) {
            if (candidates.getValue().size() < 2) continue;   // a unique size has no twin

            Map<String, List<Path>> byHash = new LinkedHashMap<>();
            for (Path file : candidates.getValue()) {
                byHash.computeIfAbsent(sha256(file), key -> new ArrayList<>()).add(file);
                hashed++;
            }
            for (Map.Entry<String, List<Path>> group : byHash.entrySet())
                if (group.getValue().size() > 1)
                    groups.add(new Group(group.getKey(), candidates.getKey(), group.getValue()));
        }
        groups.sort(Comparator.comparingLong(Group::wastedBytes).reversed());
        return new Scan(groups, files.size(), hashed);
    }

    /** Hashes a file in chunks, so its size never matters. */
    public static String sha256(Path file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[BUFFER];
        try (InputStream in = new BufferedInputStream(Files.newInputStream(file))) {
            int read;
            while ((read = in.read(buffer)) != -1) digest.update(buffer, 0, read);
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest()) hex.append(String.format("%02x", b));
        return hex.toString();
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
        Cli cli = new Cli(args, Set.of("min-size"));
        if (cli.wantsHelp()) { usage(System.out); return 0; }
        if (cli.count() == 0) return demo();
        cli.rejectUnknown(Set.of("delete", "dry-run"));

        if (cli.count() > 1)
            throw new Cli.UsageException("Give one folder to scan, not " + cli.count() + ".");
        if (cli.has("delete") && cli.has("dry-run"))
            throw new Cli.UsageException("Use either --delete or --dry-run, not both.");

        Path root = Path.of(cli.arg(0));
        if (!Files.isDirectory(root)) {
            System.err.println("Error: not a folder: " + root);
            return 3;
        }
        long minSize = cli.longOption("min-size", 1);

        Scan scan = scan(root, minSize);
        report(scan, root);
        if (scan.groups().isEmpty()) return 0;

        if (cli.has("delete") || cli.has("dry-run")) {
            long freed = removeExtras(scan, cli.has("dry-run"));
            System.out.printf("%n%s %,d bytes by keeping the first copy in each group.%n",
                    cli.has("dry-run") ? "Would free" : "Freed", freed);
        } else {
            System.out.println();
            System.out.println("Pass --dry-run to see what would be removed, or --delete to remove it.");
        }
        return 1;                                  // duplicates found is worth reporting
    }

    private static void report(Scan scan, Path root) {
        System.out.println("Scanned " + root.toAbsolutePath());
        System.out.printf("Files seen: %,d   |   files actually read: %,d   |   "
                + "duplicate groups: %,d%n%n", scan.filesSeen(), scan.filesHashed(),
                scan.groups().size());

        for (Group group : scan.groups()) {
            System.out.printf("%,d bytes each, %d copies (%s...):%n",
                    group.size(), group.files().size(), group.hash().substring(0, 12));
            for (int i = 0; i < group.files().size(); i++)
                System.out.printf("   %s %s%n", i == 0 ? "keep  " : "extra ", group.files().get(i));
            System.out.println();
        }
        System.out.printf("Wasted space: %,d bytes%n", scan.wastedBytes());
    }

    private static long removeExtras(Scan scan, boolean dryRun) throws IOException {
        long freed = 0;
        for (Group group : scan.groups()) {
            for (int i = 1; i < group.files().size(); i++) {
                Path extra = group.files().get(i);
                System.out.println((dryRun ? "would remove " : "removed ") + extra);
                if (!dryRun) Files.delete(extra);
                freed += group.size();
            }
        }
        return freed;
    }

    static void usage(PrintStream to) {
        to.println("Duplicate file finder - finds files with identical contents.");
        to.println();
        to.println("Usage:");
        to.println("  java DuplicateFinder <folder> [--min-size <bytes>] [--dry-run | --delete]");
        to.println("  java DuplicateFinder --help");
        to.println("  java DuplicateFinder                 run a self-contained demonstration");
        to.println();
        to.println("Options:");
        to.println("  --min-size <bytes>   skip files smaller than this (default 1)");
        to.println("  --dry-run            list the extra copies without touching them");
        to.println("  --delete             delete every copy after the first in each group");
        to.println();
        to.println("Exit codes: 0 nothing duplicated, 1 duplicates found, 2 wrong usage,");
        to.println("3 could not be done.");
    }

    /** Runs with no arguments: builds a small folder with known duplicates and scans it. */
    private static int demo() throws Exception {
        Path dir = Files.createTempDirectory("dupfinder-demo");
        Files.writeString(dir.resolve("report.txt"), "quarterly numbers");
        Files.writeString(dir.resolve("report-copy.txt"), "quarterly numbers");
        Files.writeString(dir.resolve("backup.txt"), "quarterly numbers");
        Files.writeString(dir.resolve("notes.txt"), "something different");
        Files.writeString(dir.resolve("also-different.txt"), "a third thing entirely");
        System.out.println("Demonstration folder: 5 files, 3 of them identical.");
        System.out.println();

        Scan scan = scan(dir, 1);
        report(scan, dir);

        System.out.println();
        System.out.println("Notice that only the files sharing a size were read.");
        System.out.println("Run with --help to scan a folder of your own.");

        try (var walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.delete(p); } catch (Exception ignored) { }
            });
        }
        return 0;
    }
}
