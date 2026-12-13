import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.*;

/**
 * Zips a folder up, lists what is inside an archive, and puts it back again.
 *
 * The restore path is the part worth reading: an archive can claim an entry called
 * "../../etc/passwd", and a naive restore would happily write there. Every entry is
 * resolved and checked against the target folder before a single byte is written.
 */
public class FolderBackup {

    /** What a backup run did. */
    public record Result(Path archive, int files, int skipped, long originalBytes, long archiveBytes) {
        public double ratio() {
            return originalBytes == 0 ? 0 : (100.0 * archiveBytes) / originalBytes;
        }
    }

    // --- the engine -------------------------------------------------------

    public static Result backup(Path source, Path archive, String excludeGlob, boolean verbose)
            throws IOException {
        PathMatcher exclude = excludeGlob == null ? null
                : FileSystems.getDefault().getPathMatcher("glob:" + excludeGlob);

        int files = 0, skipped = 0;
        long originalBytes = 0;

        try (ZipOutputStream zip = new ZipOutputStream(
                     new BufferedOutputStream(Files.newOutputStream(archive)));
             var walk = Files.walk(source)) {

            List<Path> everything = walk.filter(Files::isRegularFile).toList();
            for (Path path : everything) {
                Path relative = source.relativize(path);
                if (exclude != null
                        && (exclude.matches(relative) || exclude.matches(relative.getFileName()))) {
                    skipped++;
                    if (verbose) System.out.println("  skipped  " + relative);
                    continue;
                }
                zip.putNextEntry(new ZipEntry(relative.toString().replace('\\', '/')));
                Files.copy(path, zip);
                zip.closeEntry();
                files++;
                originalBytes += Files.size(path);
                if (verbose) System.out.println("  added    " + relative);
            }
        }
        return new Result(archive, files, skipped, originalBytes, Files.size(archive));
    }

    /**
     * Uses ZipFile rather than ZipInputStream on purpose: the uncompressed sizes live in
     * the archive's central directory at the end of the file, which only ZipFile reads.
     * Streaming through the entries would report every size as unknown.
     */
    public static List<String> list(Path archive) throws IOException {
        List<String> entries = new ArrayList<>();
        try (ZipFile zip = new ZipFile(archive.toFile())) {
            for (Enumeration<? extends ZipEntry> it = zip.entries(); it.hasMoreElements(); ) {
                ZipEntry entry = it.nextElement();
                if (!entry.isDirectory())
                    entries.add(String.format("%,10d  %s", entry.getSize(), entry.getName()));
            }
        }
        return entries;
    }

    public static int restore(Path archive, Path destination, boolean overwrite)
            throws IOException {
        Files.createDirectories(destination);
        Path root = destination.toAbsolutePath().normalize();
        int restored = 0;

        try (ZipInputStream zip = new ZipInputStream(
                new BufferedInputStream(Files.newInputStream(archive)))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                Path target = root.resolve(entry.getName()).normalize();

                // The check that stops a malicious archive escaping the target folder.
                if (!target.startsWith(root))
                    throw new IOException("Refusing to restore an entry that points outside "
                            + "the target folder: " + entry.getName());

                if (entry.isDirectory()) {
                    Files.createDirectories(target);
                } else {
                    if (Files.exists(target) && !overwrite)
                        throw new IOException(target + " already exists. Pass --overwrite to "
                                + "replace what is already there.");
                    Files.createDirectories(target.getParent());
                    Files.copy(zip, target, StandardCopyOption.REPLACE_EXISTING);
                    restored++;
                }
                zip.closeEntry();
            }
        }
        return restored;
    }

    public static long countFiles(Path dir) throws IOException {
        try (var walk = Files.walk(dir)) {
            return walk.filter(Files::isRegularFile).count();
        }
    }

    private static Path stampedName(Path source) {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path name = source.toAbsolutePath().getFileName();
        return source.toAbsolutePath().resolveSibling(name + "-backup-" + stamp + ".zip");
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
        Cli cli = new Cli(args, Set.of("out", "exclude"));
        if (cli.wantsHelp()) { usage(System.out); return 0; }
        if (cli.count() == 0) return demo();
        cli.rejectUnknown(Set.of("verbose", "overwrite"));

        String command = cli.arg(0);
        switch (command) {
            case "backup": {
                if (cli.count() != 2) throw new Cli.UsageException("Give one folder to back up.");
                Path source = Path.of(cli.arg(1));
                if (!Files.isDirectory(source)) {
                    System.err.println("Error: not a folder: " + source);
                    return 3;
                }
                String out = cli.option("out", null);
                Path archive = out == null ? stampedName(source) : Path.of(out);
                Result result = backup(source, archive, cli.option("exclude", null),
                        cli.has("verbose"));
                System.out.printf("Archived %,d file(s)%s into %s%n",
                        result.files(),
                        result.skipped() > 0 ? " (" + result.skipped() + " skipped)" : "",
                        result.archive());
                if (result.originalBytes() >= 4096)
                    System.out.printf("%,d bytes of files -> %,d bytes of archive (%.0f%%)%n",
                            result.originalBytes(), result.archiveBytes(), result.ratio());
                else
                    System.out.printf("%,d bytes of files -> %,d bytes of archive%n",
                            result.originalBytes(), result.archiveBytes());
                return 0;
            }
            case "restore": {
                if (cli.count() != 3)
                    throw new Cli.UsageException("Give an archive and a folder to restore into.");
                Path archive = Path.of(cli.arg(1));
                if (!Files.isRegularFile(archive)) {
                    System.err.println("Error: no such archive: " + archive);
                    return 3;
                }
                int restored = restore(archive, Path.of(cli.arg(2)), cli.has("overwrite"));
                System.out.printf("Restored %,d file(s) into %s%n", restored, cli.arg(2));
                return 0;
            }
            case "list": {
                if (cli.count() != 2) throw new Cli.UsageException("Give one archive to list.");
                Path archive = Path.of(cli.arg(1));
                if (!Files.isRegularFile(archive)) {
                    System.err.println("Error: no such archive: " + archive);
                    return 3;
                }
                List<String> entries = list(archive);
                entries.forEach(System.out::println);
                System.out.printf("%n%,d file(s) in %s%n", entries.size(), archive);
                return 0;
            }
            default:
                throw new Cli.UsageException("Unknown command '" + command
                        + "'. Use backup, restore or list.");
        }
    }

    static void usage(PrintStream to) {
        to.println("Folder backup - zip a folder up, look inside the archive, and restore it.");
        to.println();
        to.println("Usage:");
        to.println("  java FolderBackup backup <folder> [--out <archive.zip>] [--exclude <glob>]");
        to.println("                                    [--verbose]");
        to.println("  java FolderBackup list <archive.zip>");
        to.println("  java FolderBackup restore <archive.zip> <target-folder> [--overwrite]");
        to.println("  java FolderBackup --help");
        to.println("  java FolderBackup                    run a self-contained demonstration");
        to.println();
        to.println("Options:");
        to.println("  --out <file>      where to write the archive (default: a timestamped name)");
        to.println("  --exclude <glob>  skip matching files, for example '*.class' or 'target/**'");
        to.println("  --verbose         list every file as it is added or skipped");
        to.println("  --overwrite       allow restore to replace files that already exist");
        to.println();
        to.println("Exit codes: 0 done, 2 wrong usage, 3 could not be done.");
    }

    /** Runs with no arguments: backs up a temporary folder, lists it, and restores it. */
    private static int demo() throws Exception {
        Path work = Files.createTempDirectory("backup-demo");
        Path source = work.resolve("project");
        Files.createDirectories(source.resolve("docs"));
        Files.writeString(source.resolve("README.md"), "# My Project\n\nNotes go here.\n");
        Files.writeString(source.resolve("Main.java"), "class Main { }\n");
        Files.writeString(source.resolve("Main.class"), "(pretend bytecode)\n");
        Files.writeString(source.resolve("docs/guide.txt"), "how to use this thing\n");
        System.out.println("Source folder holds " + countFiles(source) + " files.");

        Path archive = work.resolve("project-backup.zip");
        Result result = backup(source, archive, "*.class", false);
        System.out.printf("Archived %,d file(s), skipped %,d matching *.class%n",
                result.files(), result.skipped());

        System.out.println("\nInside the archive:");
        list(archive).forEach(line -> System.out.println("  " + line));

        Path restored = work.resolve("restored");
        int count = restore(archive, restored, false);
        System.out.printf("%nRestored %,d file(s); the tree now holds %,d.%n",
                count, countFiles(restored));
        System.out.println("Contents match the original: "
                + Files.readString(source.resolve("README.md"))
                       .equals(Files.readString(restored.resolve("README.md"))));

        System.out.println("\nAn archive that tried to write outside the target folder would be "
                + "rejected before anything was written.");

        try (var walk = Files.walk(work)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.delete(p); } catch (Exception ignored) { }
            });
        }
        System.out.println("Run with --help to back up a folder of your own.");
        return 0;
    }
}
