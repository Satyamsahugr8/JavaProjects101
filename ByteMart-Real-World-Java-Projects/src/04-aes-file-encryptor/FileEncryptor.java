import javax.crypto.*;
import javax.crypto.spec.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.*;

/**
 * Encrypts and decrypts files with AES-256 in GCM mode, streaming them a chunk at a
 * time so a file larger than memory is handled just as easily as a small one.
 *
 * The password never becomes the key directly: PBKDF2 stretches it with a random salt,
 * and the salt and nonce are written at the front of the encrypted file so decryption
 * needs nothing but the password.
 */
public class FileEncryptor {

    private static final int SALT_LEN = 16, IV_LEN = 12, TAG_BITS = 128;
    private static final int ITERATIONS = 65_536, KEY_BITS = 256;
    private static final int BUFFER = 64 * 1024;

    // --- the engine -------------------------------------------------------

    public static void encrypt(Path in, Path out, char[] password) throws Exception {
        byte[] salt = new byte[SALT_LEN], iv = new byte[IV_LEN];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);
        random.nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt), new GCMParameterSpec(TAG_BITS, iv));

        try (InputStream source = new BufferedInputStream(Files.newInputStream(in));
             OutputStream target = new BufferedOutputStream(Files.newOutputStream(out))) {
            target.write(salt);           // the header is deliberately not secret
            target.write(iv);
            pump(cipher, source, target);
        }
    }

    public static void decrypt(Path in, Path out, char[] password) throws Exception {
        try (InputStream source = new BufferedInputStream(Files.newInputStream(in))) {
            byte[] salt = source.readNBytes(SALT_LEN);
            byte[] iv = source.readNBytes(IV_LEN);
            if (salt.length < SALT_LEN || iv.length < IV_LEN)
                throw new IOException("This file is too short to be an encrypted archive.");

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt), new GCMParameterSpec(TAG_BITS, iv));

            try (OutputStream target = new BufferedOutputStream(Files.newOutputStream(out))) {
                pump(cipher, source, target);
            }
        }
    }

    /**
     * Pushes the stream through the cipher in chunks.
     *
     * This is written by hand rather than with CipherInputStream on purpose: that class
     * swallows the authentication failure at the end of a GCM stream, so a wrong password
     * would quietly produce a truncated file instead of an error. Calling doFinal()
     * ourselves means a bad tag is reported, which is the whole point of authenticated
     * encryption.
     */
    private static void pump(Cipher cipher, InputStream source, OutputStream target)
            throws Exception {
        byte[] buffer = new byte[BUFFER];
        int read;
        while ((read = source.read(buffer)) != -1) {
            byte[] chunk = cipher.update(buffer, 0, read);
            if (chunk != null) target.write(chunk);
        }
        byte[] last = cipher.doFinal();     // verifies the tag on decryption
        if (last != null) target.write(last);
    }

    private static SecretKey deriveKey(char[] password, byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
        return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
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
        Cli cli = new Cli(args, Set.of("password"));
        if (cli.wantsHelp()) { usage(System.out); return 0; }
        if (cli.count() == 0) { demo(); return 0; }
        cli.rejectUnknown(Set.of("force"));

        String command = cli.arg(0);
        if (!command.equals("encrypt") && !command.equals("decrypt"))
            throw new Cli.UsageException("Unknown command '" + command + "'. Use encrypt or decrypt.");
        if (cli.count() != 3)
            throw new Cli.UsageException("Give an input file and an output file.");

        Path in = Path.of(cli.arg(1));
        Path out = Path.of(cli.arg(2));
        if (!Files.isRegularFile(in)) {
            System.err.println("Error: no such file: " + in);
            return 3;
        }
        if (Files.exists(out) && !cli.has("force")) {
            System.err.println("Error: " + out + " already exists. Pass --force to overwrite it.");
            return 3;
        }

        boolean encrypting = command.equals("encrypt");
        char[] password = readPassword(cli, encrypting);
        long started = System.currentTimeMillis();
        try {
            if (encrypting) encrypt(in, out, password);
            else decrypt(in, out, password);
        } catch (AEADBadTagException e) {
            Files.deleteIfExists(out);      // never leave a half-written file behind
            System.err.println("Error: wrong password, or this file has been altered "
                    + "since it was encrypted.");
            return 3;
        } catch (Exception e) {
            Files.deleteIfExists(out);
            throw e;
        } finally {
            Arrays.fill(password, '\0');   // do not leave the password sitting in memory
        }

        long millis = Math.max(1, System.currentTimeMillis() - started);
        System.out.printf("%s: %s (%,d bytes) -> %s (%,d bytes) in %,d ms%n",
                encrypting ? "Encrypted" : "Decrypted",
                in, Files.size(in), out, Files.size(out), millis);
        return 0;
    }

    /** Reads the password from --password, or asks for it without echoing to the screen. */
    private static char[] readPassword(Cli cli, boolean confirm) throws IOException {
        String supplied = cli.option("password", null);
        if (supplied != null) return supplied.toCharArray();

        Console console = System.console();
        if (console != null) {
            char[] first = console.readPassword("Password: ");
            if (confirm) {
                char[] again = console.readPassword("Confirm password: ");
                if (!Arrays.equals(first, again))
                    throw new Cli.UsageException("The two passwords did not match.");
                Arrays.fill(again, '\0');
            }
            return first;
        }

        // No interactive terminal (for example when input is piped in).
        System.out.print("Password: ");
        System.out.flush();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.isEmpty())
            throw new Cli.UsageException("A password is needed. Use --password or type one in.");
        return line.toCharArray();
    }

    static void usage(PrintStream to) {
        to.println("AES-256 file encryptor - authenticated encryption with a password.");
        to.println();
        to.println("Usage:");
        to.println("  java FileEncryptor encrypt <input> <output> [--password <pw>] [--force]");
        to.println("  java FileEncryptor decrypt <input> <output> [--password <pw>] [--force]");
        to.println("  java FileEncryptor --help");
        to.println("  java FileEncryptor                 run a self-contained demonstration");
        to.println();
        to.println("Options:");
        to.println("  --password <pw>   the password; if left out, you are asked for it privately");
        to.println("  --force           overwrite the output file if it already exists");
        to.println();
        to.println("Exit codes: 0 done, 2 wrong usage, 3 could not be done.");
        to.println();
        to.println("Passing --password puts the password into your shell history and into the");
        to.println("process list where others can read it. Prefer being asked for it.");
    }

    /** Runs with no arguments: encrypts and decrypts a temporary file to prove it works. */
    private static void demo() throws Exception {
        Path work = Files.createTempDirectory("encryptor-demo");
        Path plain = work.resolve("secret.txt");
        Path locked = work.resolve("secret.enc");
        Path opened = work.resolve("secret-back.txt");

        String message = "ByteMart confidential: the new pack launches on Friday.";
        Files.writeString(plain, message);
        System.out.println("Plain file  : " + Files.size(plain) + " bytes");

        encrypt(plain, locked, "correct horse battery staple".toCharArray());
        System.out.println("Encrypted   : " + Files.size(locked) + " bytes "
                + "(16 salt + 12 nonce + ciphertext + 16 tag)");
        System.out.println("On disk     : "
                + Base64.getEncoder().encodeToString(Files.readAllBytes(locked)).substring(0, 40) + "...");

        decrypt(locked, opened, "correct horse battery staple".toCharArray());
        String recovered = Files.readString(opened);
        System.out.println("Decrypted   : " + recovered);
        System.out.println("Round trip  : " + (message.equals(recovered) ? "identical" : "MISMATCH"));

        try {
            decrypt(locked, work.resolve("nope.txt"), "wrong password".toCharArray());
            System.out.println("ERROR: the wrong password was accepted!");
        } catch (AEADBadTagException e) {
            System.out.println("Wrong password rejected by the authentication tag.");
        }

        try (var walk = Files.walk(work)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.delete(p); } catch (Exception ignored) { }
            });
        }
        System.out.println();
        System.out.println("That was the demonstration. Run with --help to encrypt your own files.");
    }
}
