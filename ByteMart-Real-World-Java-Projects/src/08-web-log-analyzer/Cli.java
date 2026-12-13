import java.util.*;

/**
 * A very small command-line parser, shared by the tools in this pack.
 *
 * It understands three things and nothing more:
 *   --flag              a switch that is either present or not
 *   --option value      an option that takes the next argument as its value
 *   --option=value      the same option written with an equals sign
 * anything else is a positional argument, in the order it was given.
 */
public final class Cli {

    /** Thrown when the command line does not make sense. Tools print usage and exit with 2. */
    public static class UsageException extends RuntimeException {
        public UsageException(String message) { super(message); }
    }

    private final Set<String> flags = new LinkedHashSet<>();
    private final Map<String, String> options = new LinkedHashMap<>();
    private final List<String> positional = new ArrayList<>();

    /**
     * @param args       the raw arguments handed to main
     * @param valueNames the options that expect a value, for example Set.of("out", "context")
     */
    public Cli(String[] args, Set<String> valueNames) {
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];

            if (arg.equals("-h")) { flags.add("help"); continue; }
            if (!arg.startsWith("--")) { positional.add(arg); continue; }

            String name = arg.substring(2);
            String inline = null;
            int equals = name.indexOf('=');
            if (equals >= 0) {
                inline = name.substring(equals + 1);
                name = name.substring(0, equals);
            }
            if (name.isEmpty()) throw new UsageException("Empty option name in: " + arg);

            if (valueNames.contains(name)) {
                if (inline != null) options.put(name, inline);
                else if (i + 1 < args.length) options.put(name, args[++i]);
                else throw new UsageException("Option --" + name + " needs a value.");
            } else {
                if (inline != null)
                    throw new UsageException("Option --" + name + " does not take a value.");
                flags.add(name);
            }
        }
    }

    public boolean has(String flag) { return flags.contains(flag); }

    public boolean wantsHelp() { return flags.contains("help"); }

    public String option(String name, String fallback) {
        return options.getOrDefault(name, fallback);
    }

    public long longOption(String name, long fallback) {
        String raw = options.get(name);
        if (raw == null) return fallback;
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            throw new UsageException("--" + name + " needs a whole number, but got: " + raw);
        }
    }

    public int intOption(String name, int fallback) {
        return (int) longOption(name, fallback);
    }

    public List<String> args() { return positional; }

    public String arg(int index) {
        return index < positional.size() ? positional.get(index) : null;
    }

    public int count() { return positional.size(); }

    /** Rejects anything the tool does not recognise, so a typo is never silently ignored. */
    public void rejectUnknown(Set<String> knownFlags) {
        for (String flag : flags)
            if (!flag.equals("help") && !knownFlags.contains(flag))
                throw new UsageException("Unknown option: --" + flag);
    }
}
