import javax.crypto.*;
import javax.crypto.spec.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.*;

public class PasswordVault {
    private static final int SALT_LEN = 16, IV_LEN = 12, TAG_BITS = 128;
    private static final int ITERATIONS = 65_536, KEY_BITS = 256;

    private final Map<String, String> entries = new LinkedHashMap<>();

    void put(String name, String secret) { entries.put(name, secret); }
    String get(String name) { return entries.get(name); }
    Set<String> names() { return entries.keySet(); }

    void save(Path file, char[] master) throws Exception {
        StringBuilder sb = new StringBuilder();
        entries.forEach((k, v) -> sb.append(k).append('\t').append(v).append('\n'));
        Files.write(file, encrypt(sb.toString().getBytes(StandardCharsets.UTF_8), master));
    }

    void load(Path file, char[] master) throws Exception {
        byte[] plain = decrypt(Files.readAllBytes(file), master);
        entries.clear();
        for (String line : new String(plain, StandardCharsets.UTF_8).split("\n")) {
            if (line.isEmpty()) continue;
            String[] parts = line.split("\t", 2);
            entries.put(parts[0], parts[1]);
        }
    }

    // --- crypto (AES-GCM + PBKDF2) ---
    private static byte[] encrypt(byte[] plaintext, char[] password) throws Exception {
        byte[] salt = new byte[SALT_LEN], iv = new byte[IV_LEN];
        SecureRandom rnd = new SecureRandom();
        rnd.nextBytes(salt); rnd.nextBytes(iv);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt), new GCMParameterSpec(TAG_BITS, iv));
        byte[] ct = cipher.doFinal(plaintext);
        byte[] out = new byte[SALT_LEN + IV_LEN + ct.length];
        System.arraycopy(salt, 0, out, 0, SALT_LEN);
        System.arraycopy(iv, 0, out, SALT_LEN, IV_LEN);
        System.arraycopy(ct, 0, out, SALT_LEN + IV_LEN, ct.length);
        return out;
    }

    private static byte[] decrypt(byte[] blob, char[] password) throws Exception {
        byte[] salt = Arrays.copyOfRange(blob, 0, SALT_LEN);
        byte[] iv = Arrays.copyOfRange(blob, SALT_LEN, SALT_LEN + IV_LEN);
        byte[] ct = Arrays.copyOfRange(blob, SALT_LEN + IV_LEN, blob.length);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt), new GCMParameterSpec(TAG_BITS, iv));
        return cipher.doFinal(ct);
    }

    private static SecretKey deriveKey(char[] password, byte[] salt) throws Exception {
        SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
        return new SecretKeySpec(f.generateSecret(spec).getEncoded(), "AES");
    }

    public static void main(String[] args) throws Exception {
        Path file = Path.of("vault.enc");
        char[] master = "MyMasterPass!2026".toCharArray();

        PasswordVault vault = new PasswordVault();
        vault.put("github", "gh_pat_abc123xyz");
        vault.put("email", "hunter2");
        vault.put("aws", "AKIA-secret-key");
        vault.save(file, master);
        System.out.println("Saved encrypted vault: " + Files.size(file) + " bytes on disk");

        PasswordVault reopened = new PasswordVault();
        reopened.load(file, "MyMasterPass!2026".toCharArray());
        System.out.println("Unlocked. Stored names: " + reopened.names());
        System.out.println("github secret -> " + reopened.get("github"));

        try {
            new PasswordVault().load(file, "wrong-master".toCharArray());
            System.out.println("ERROR: wrong master password unlocked the vault!");
        } catch (Exception e) {
            System.out.println("Wrong master password rejected (" + e.getClass().getSimpleName() + ").");
        }

        Files.deleteIfExists(file);
    }
}
