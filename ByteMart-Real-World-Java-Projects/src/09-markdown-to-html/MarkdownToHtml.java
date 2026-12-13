import java.io.PrintStream;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/**
 * Converts Markdown into HTML: headings, paragraphs, bullet and numbered lists,
 * block quotes, horizontal rules, fenced code blocks, and inline bold, italic,
 * code and links.
 *
 * Written as a small state machine over the lines rather than a full parser, which
 * is exactly how the first version of most Markdown tools starts out.
 */
public class MarkdownToHtml {

    private static final Pattern ORDERED = Pattern.compile("^\\d+\\.\\s+(.*)$");

    private static final String DEFAULT_CSS = String.join("\n",
        "body { max-width: 46rem; margin: 3rem auto; padding: 0 1.25rem;",
        "       font: 16px/1.7 -apple-system, Segoe UI, Roboto, sans-serif; color: #1f2233; }",
        "h1, h2, h3 { line-height: 1.25; margin-top: 2rem; }",
        "code { background: #f2f3f7; padding: 0.15em 0.4em; border-radius: 4px; font-size: 0.9em; }",
        "pre { background: #1c1f2b; color: #e8e9f0; padding: 1rem; border-radius: 8px;",
        "      overflow-x: auto; }",
        "pre code { background: none; color: inherit; padding: 0; }",
        "blockquote { margin: 1rem 0; padding: 0.4rem 1rem; border-left: 3px solid #6c5ce7;",
        "             background: #f7f6ff; color: #444; }",
        "a { color: #5546d6; }",
        "hr { border: none; border-top: 1px solid #e2e3ec; margin: 2rem 0; }");

    // --- the engine -------------------------------------------------------

    public static String convert(String markdown) {
        StringBuilder html = new StringBuilder();
        boolean inCode = false;
        String openList = null;

        for (String raw : markdown.split("\n", -1)) {
            String line = raw.strip();

            if (line.startsWith("```")) {                       // fenced code block
                if (inCode) {
                    html.append("</code></pre>\n");
                    inCode = false;
                } else {
                    openList = closeList(html, openList);
                    html.append("<pre><code>");
                    inCode = true;
                }
                continue;
            }
            if (inCode) { html.append(escape(raw)).append("\n"); continue; }

            if (line.startsWith("- ") || line.startsWith("* ")) {
                openList = openList(html, openList, "ul");
                html.append("  <li>").append(inline(line.substring(2))).append("</li>\n");
                continue;
            }
            Matcher ordered = ORDERED.matcher(line);
            if (ordered.matches()) {
                openList = openList(html, openList, "ol");
                html.append("  <li>").append(inline(ordered.group(1))).append("</li>\n");
                continue;
            }
            openList = closeList(html, openList);

            if (line.equals("---") || line.equals("***")) {
                html.append("<hr>\n");
            } else if (line.startsWith(">")) {
                html.append("<blockquote>").append(inline(line.substring(1).strip()))
                    .append("</blockquote>\n");
            } else if (line.startsWith("#")) {
                int level = 0;
                while (level < line.length() && line.charAt(level) == '#') level++;
                level = Math.min(level, 6);
                String text = line.substring(level).trim();
                html.append("<h").append(level).append(">").append(inline(text))
                    .append("</h").append(level).append(">\n");
            } else if (!line.isBlank()) {
                html.append("<p>").append(inline(line)).append("</p>\n");
            }
        }
        closeList(html, openList);
        return html.toString();
    }

    private static String openList(StringBuilder html, String open, String wanted) {
        if (wanted.equals(open)) return open;
        if (open != null) html.append("</").append(open).append(">\n");
        html.append("<").append(wanted).append(">\n");
        return wanted;
    }

    private static String closeList(StringBuilder html, String open) {
        if (open != null) html.append("</").append(open).append(">\n");
        return null;
    }

    /** Inline formatting: bold, italic, code and links. */
    private static String inline(String text) {
        String out = escape(text);
        out = out.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");
        out = out.replaceAll("\\*(.+?)\\*", "<em>$1</em>");
        out = out.replaceAll("`([^`]+)`", "<code>$1</code>");
        out = out.replaceAll("\\[(.+?)\\]\\((.+?)\\)", "<a href=\"$2\">$1</a>");
        return out;
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Wraps the converted body in a full HTML document with a stylesheet. */
    public static String document(String body, String title, String css) {
        return "<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n" +
               "<meta charset=\"utf-8\">\n" +
               "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n" +
               "<title>" + escape(title) + "</title>\n" +
               "<style>\n" + css + "\n</style>\n" +
               "</head>\n<body>\n" + body + "</body>\n</html>\n";
    }

    /** Uses the first heading as the page title when none was given. */
    public static String titleFrom(String markdown, String fallback) {
        for (String line : markdown.split("\n")) {
            String trimmed = line.strip();
            if (trimmed.startsWith("# ")) return trimmed.substring(2).strip();
        }
        return fallback;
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
        Cli cli = new Cli(args, Set.of("out", "title", "css"));
        if (cli.wantsHelp()) { usage(System.out); return 0; }
        if (cli.count() == 0) return demo();
        cli.rejectUnknown(Set.of("fragment"));

        if (cli.count() > 1)
            throw new Cli.UsageException("Give one Markdown file, not " + cli.count() + ".");
        Path input = Path.of(cli.arg(0));
        if (!Files.isRegularFile(input)) {
            System.err.println("Error: no such file: " + input);
            return 3;
        }

        String markdown = Files.readString(input);
        String body = convert(markdown);

        String output;
        if (cli.has("fragment")) {
            output = body;
        } else {
            String css = DEFAULT_CSS;
            String cssFile = cli.option("css", null);
            if (cssFile != null) {
                Path path = Path.of(cssFile);
                if (!Files.isRegularFile(path)) {
                    System.err.println("Error: no such stylesheet: " + path);
                    return 3;
                }
                css = Files.readString(path);
            }
            String title = cli.option("title", titleFrom(markdown, input.getFileName().toString()));
            output = document(body, title, css);
        }

        String target = cli.option("out", null);
        if (target == null) {
            System.out.print(output);                 // straight to stdout, so it can be piped
        } else {
            Files.writeString(Path.of(target), output);
            System.err.printf("Wrote %s (%,d characters from %,d of Markdown)%n",
                    target, output.length(), markdown.length());
        }
        return 0;
    }

    static void usage(PrintStream to) {
        to.println("Markdown to HTML - converts a Markdown file into a styled web page.");
        to.println();
        to.println("Usage:");
        to.println("  java MarkdownToHtml <file.md> [--out <file.html>] [options]");
        to.println("  java MarkdownToHtml --help");
        to.println("  java MarkdownToHtml                  run a self-contained demonstration");
        to.println();
        to.println("Options:");
        to.println("  --out <file>      write to a file (otherwise the HTML goes to stdout)");
        to.println("  --title <text>    page title (otherwise the first heading is used)");
        to.println("  --css <file>      use your own stylesheet instead of the built-in one");
        to.println("  --fragment        emit only the converted body, with no page wrapper");
        to.println();
        to.println("Exit codes: 0 done, 2 wrong usage, 3 could not be done.");
        to.println();
        to.println("Because the HTML goes to stdout by default, it composes with other tools:");
        to.println("  java MarkdownToHtml README.md --fragment | grep '<h2>'");
    }

    /** Runs with no arguments: converts a built-in sample and prints the result. */
    private static int demo() {
        String sample = String.join("\n",
            "# ByteMart Digital",
            "",
            "A **premium** developer course brand for *Indian* developers.",
            "",
            "## What we ship",
            "",
            "- Course bundles with `source code`",
            "- Polished PDF deliverables",
            "- A [community](https://t.me/bytemartcodingcommunity) on Telegram",
            "",
            "## Getting started",
            "",
            "1. Unzip the pack",
            "2. Open any project folder",
            "3. Run it",
            "",
            "> Everything runs on a plain JDK.",
            "",
            "---",
            "",
            "```",
            "System.out.println(\"Hello, ByteMart\");",
            "```");

        System.out.println("Converting a built-in sample document:");
        System.out.println();
        System.out.println(convert(sample));
        System.out.println("Title picked up from the first heading: " + titleFrom(sample, "untitled"));
        System.out.println();
        System.out.println("Run with --help to convert a file of your own.");
        return 0;
    }
}
