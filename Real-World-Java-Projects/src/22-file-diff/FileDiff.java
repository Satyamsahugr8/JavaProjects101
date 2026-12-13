import java.io.PrintStream;
import java.nio.file.*;
import java.util.*;

/**
 * Compares two text files and reports what changed, in the same unified format
 * that git and patch use - so its output can be read by people and by tools.
 *
 * The comparison is a longest-common-subsequence walk: the lines both files share,
 * in order, are the ones left untouched, and everything else is an insertion or a
 * deletion.
 */
public class FileDiff {

    /** One line of the comparison: kept, removed, or added. */
    public record Edit(char kind, String text, int oldNo, int newNo) { }

    // --- the engine -------------------------------------------------------

    public static List<Edit> compare(List<String> a, List<String> b, boolean ignoreSpace) {
        List<String> keyA = keys(a, ignoreSpace);
        List<String> keyB = keys(b, ignoreSpace);
        int n = a.size(), m = b.size();

        int[][] dp = new int[n + 1][m + 1];
        for (int i = n - 1; i >= 0; i--)
            for (int j = m - 1; j >= 0; j--)
                dp[i][j] = keyA.get(i).equals(keyB.get(j))
                        ? dp[i + 1][j + 1] + 1
                        : Math.max(dp[i + 1][j], dp[i][j + 1]);

        List<Edit> edits = new ArrayList<>();
        int i = 0, j = 0, oldNo = 0, newNo = 0;
        while (i < n && j < m) {
            if (keyA.get(i).equals(keyB.get(j))) {
                oldNo++; newNo++;
                edits.add(new Edit(' ', a.get(i), oldNo, newNo));
                i++; j++;
            } else if (dp[i + 1][j] >= dp[i][j + 1]) {
                oldNo++;
                edits.add(new Edit('-', a.get(i), oldNo, newNo));
                i++;
            } else {
                newNo++;
                edits.add(new Edit('+', b.get(j), oldNo, newNo));
                j++;
            }
        }
        while (i < n) { oldNo++; edits.add(new Edit('-', a.get(i++), oldNo, newNo)); }
        while (j < m) { newNo++; edits.add(new Edit('+', b.get(j++), oldNo, newNo)); }
        return edits;
    }

    private static List<String> keys(List<String> lines, boolean ignoreSpace) {
        if (!ignoreSpace) return lines;
        List<String> out = new ArrayList<>(lines.size());
        for (String line : lines) out.add(line.strip());
        return out;
    }

    public static boolean identical(List<Edit> edits) {
        for (Edit e : edits) if (e.kind() != ' ') return false;
        return true;
    }

    /** Groups the changes into hunks with a few unchanged lines around them for context. */
    public static List<String> unified(List<Edit> edits, int context,
                                       String oldName, String newName) {
        List<Integer> changed = new ArrayList<>();
        for (int i = 0; i < edits.size(); i++)
            if (edits.get(i).kind() != ' ') changed.add(i);
        if (changed.isEmpty()) return List.of();

        List<int[]> ranges = new ArrayList<>();
        for (int index : changed) {
            int from = Math.max(0, index - context);
            int to = Math.min(edits.size() - 1, index + context);
            if (!ranges.isEmpty() && from <= ranges.get(ranges.size() - 1)[1] + 1)
                ranges.get(ranges.size() - 1)[1] = Math.max(ranges.get(ranges.size() - 1)[1], to);
            else
                ranges.add(new int[]{from, to});
        }

        List<String> out = new ArrayList<>();
        out.add("--- " + oldName);
        out.add("+++ " + newName);
        for (int[] range : ranges) {
            int oldStart = -1, newStart = -1, oldCount = 0, newCount = 0;
            for (int i = range[0]; i <= range[1]; i++) {
                Edit e = edits.get(i);
                if (e.kind() != '+') { if (oldStart < 0) oldStart = e.oldNo(); oldCount++; }
                if (e.kind() != '-') { if (newStart < 0) newStart = e.newNo(); newCount++; }
            }
            if (oldStart < 0) oldStart = edits.get(range[0]).oldNo() + 1;
            if (newStart < 0) newStart = edits.get(range[0]).newNo() + 1;

            out.add(String.format("@@ -%d,%d +%d,%d @@", oldStart, oldCount, newStart, newCount));
            for (int i = range[0]; i <= range[1]; i++) {
                Edit e = edits.get(i);
                out.add(e.kind() + e.text());
            }
        }
        return out;
    }

    /** The same comparison laid out in two columns, which is easier to read on screen. */
    public static List<String> sideBySide(List<Edit> edits, int width) {
        List<String> out = new ArrayList<>();
        for (Edit e : edits) {
            String left = e.kind() == '+' ? "" : e.text();
            String right = e.kind() == '-' ? "" : e.text();
            char marker = switch (e.kind()) {
                case '-' -> '<';
                case '+' -> '>';
                default -> ' ';
            };
            out.add(String.format("%-" + width + "s %c %s", clip(left, width), marker, right));
        }
        return out;
    }

    private static String clip(String text, int width) {
        return text.length() <= width ? text : text.substring(0, width - 1) + "\u2026";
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
        Cli cli = new Cli(args, Set.of("context", "width"));
        if (cli.wantsHelp()) { usage(System.out); return 0; }
        if (cli.count() == 0) return demo();
        cli.rejectUnknown(Set.of("side-by-side", "ignore-space", "brief"));

        if (cli.count() != 2)
            throw new Cli.UsageException("Give exactly two files to compare.");
        Path oldFile = Path.of(cli.arg(0));
        Path newFile = Path.of(cli.arg(1));
        for (Path file : List.of(oldFile, newFile))
            if (!Files.isRegularFile(file)) {
                System.err.println("Error: no such file: " + file);
                return 3;
            }

        List<Edit> edits = compare(Files.readAllLines(oldFile), Files.readAllLines(newFile),
                cli.has("ignore-space"));

        if (identical(edits)) {
            if (!cli.has("brief")) System.out.println("The two files are identical.");
            else System.out.println("identical");
            return 0;
        }
        if (cli.has("brief")) {
            System.out.println("Files " + oldFile + " and " + newFile + " differ.");
            return 1;
        }

        if (cli.has("side-by-side"))
            sideBySide(edits, cli.intOption("width", 44)).forEach(System.out::println);
        else
            unified(edits, cli.intOption("context", 3),
                    oldFile.toString(), newFile.toString()).forEach(System.out::println);

        summarise(edits);
        return 1;                                   // differences found
    }

    private static void summarise(List<Edit> edits) {
        int added = 0, removed = 0;
        for (Edit e : edits) {
            if (e.kind() == '+') added++;
            else if (e.kind() == '-') removed++;
        }
        System.out.printf("%n%d line(s) added, %d removed.%n", added, removed);
    }

    static void usage(PrintStream to) {
        to.println("File diff - compares two text files and shows what changed.");
        to.println();
        to.println("Usage:");
        to.println("  java FileDiff <old-file> <new-file> [options]");
        to.println("  java FileDiff --help");
        to.println("  java FileDiff                        run a self-contained demonstration");
        to.println();
        to.println("Options:");
        to.println("  --context <n>     unchanged lines to show around each change (default 3)");
        to.println("  --side-by-side    two-column layout instead of unified format");
        to.println("  --width <n>       column width for --side-by-side (default 44)");
        to.println("  --ignore-space    ignore leading and trailing whitespace");
        to.println("  --brief           only say whether the files differ");
        to.println();
        to.println("Exit codes: 0 identical, 1 they differ, 2 wrong usage, 3 could not be done.");
        to.println("That is the same contract as the diff command, so it works in a script:");
        to.println("  if java FileDiff a.txt b.txt --brief; then echo same; fi");
    }

    /** Runs with no arguments: compares two versions of a small class. */
    private static int demo() {
        List<String> before = List.of(
                "public class Greeter {",
                "    private final String prefix = \"Hi\";",
                "",
                "    void hello() {",
                "        print(prefix);",
                "    }",
                "}");
        List<String> after = List.of(
                "public class Greeter {",
                "    private final String prefix = \"Hi\";",
                "",
                "    void hello(String name) {",
                "        print(prefix + \", \" + name);",
                "        log(name);",
                "    }",
                "}");

        System.out.println("Comparing two versions of Greeter.java:");
        System.out.println();
        List<Edit> edits = compare(before, after, false);
        unified(edits, 3, "Greeter.java (before)", "Greeter.java (after)").forEach(System.out::println);
        summarise(edits);
        System.out.println();
        System.out.println("Run with --help to compare files of your own.");
        return 0;
    }
}
