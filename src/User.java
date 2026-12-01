import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.util.Base64;
import java.time.Instant;
import java.time.Duration;

public class User {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    private String username;
    private String passwordHash;
    private String salt;
    private String role;

    private int failedAttempts;
    private boolean locked;
    private Instant lockUntil;

    // Create new user
    public User(String username, String password, String role) {

        this.username = username;
        this.role = role;

        this.salt = generateSalt();
        this.passwordHash = hashPassword(password, salt);

        this.failedAttempts = 0;
        this.locked = false;
        this.lockUntil = null;
    }

    // Load old user
    public User(String username, String salt,
                String passwordHash, String role) {

        this(username, salt, passwordHash, role, 0, "");
    }

    // Load user with lock information
    public User(String username, String salt,
                String passwordHash, String role,
                int failedAttempts, String lockUntil) {

        this.username = username;
        this.salt = salt;
        this.passwordHash = passwordHash;
        this.role = role;

        this.failedAttempts = Math.max(0, failedAttempts);

        if (lockUntil != null && !lockUntil.isEmpty()) {
            this.lockUntil = Instant.parse(lockUntil);
        } else {
            this.lockUntil = null;
        }

        this.locked = this.lockUntil != null
                && Instant.now().isBefore(this.lockUntil);
    }

    private String generateSalt() {

        byte[] bytes = new byte[16];

        new SecureRandom().nextBytes(bytes);

        return Base64.getEncoder().encodeToString(bytes);
    }

    // New PBKDF2 password hashing
    private String hashPassword(String password, String salt) {

        try {

            byte[] saltBytes = Base64.getDecoder().decode(salt);

            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    saltBytes,
                    ITERATIONS,
                    KEY_LENGTH
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return "PBKDF2$" + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {

            throw new RuntimeException("Password hashing failed.");
        }
    }

    // Verify password
    public boolean verifyPassword(String password) {

        try {

            if (passwordHash.startsWith("PBKDF2$")) {

                String[] parts = passwordHash.split("\\$", 3);

                int iterations = Integer.parseInt(parts[1]);

                byte[] expectedHash =
                        Base64.getDecoder().decode(parts[2]);

                byte[] saltBytes =
                        Base64.getDecoder().decode(salt);

                KeySpec spec = new PBEKeySpec(
                        password.toCharArray(),
                        saltBytes,
                        iterations,
                        KEY_LENGTH
                );

                SecretKeyFactory factory =
                        SecretKeyFactory.getInstance(
                                "PBKDF2WithHmacSHA256"
                        );

                byte[] enteredHash =
                        factory.generateSecret(spec).getEncoded();

                return MessageDigest.isEqual(
                        expectedHash,
                        enteredHash
                );
            }

            // Support old SHA-256 accounts
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] oldHash = digest.digest(
                    (salt + password).getBytes(
                            java.nio.charset.StandardCharsets.UTF_8
                    )
            );

            String enteredHash =
                    Base64.getEncoder().encodeToString(oldHash);

            return MessageDigest.isEqual(
                    passwordHash.getBytes(
                            java.nio.charset.StandardCharsets.UTF_8
                    ),
                    enteredHash.getBytes(
                            java.nio.charset.StandardCharsets.UTF_8
                    )
            );

        } catch (Exception e) {

            return false;
        }
    }

    // Check whether password needs upgrading
    public boolean needsUpgrade() {

        return !passwordHash.startsWith("PBKDF2$");
    }

    // Upgrade old password hash
    public void upgradePassword(String password) {

        salt = generateSalt();
        passwordHash = hashPassword(password, salt);
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getSalt() {
        return salt;
    }

    public String getRole() {
        return role;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public String getLockUntilStorage() {

        if (lockUntil == null) {
            return "";
        }

        return lockUntil.toString();
    }

    // Check account lock
    public boolean isLocked() {

        if (locked && lockUntil != null) {

            if (!Instant.now().isBefore(lockUntil)) {

                locked = false;
                failedAttempts = 0;
                lockUntil = null;
            }
        }

        return locked;
    }

    // Increase failed attempts
    public void increaseFailedAttempts() {

        if (isLocked()) {
            return;
        }

        failedAttempts++;

        if (failedAttempts >= 3) {

            locked = true;

            lockUntil = Instant.now().plus(
                    Duration.ofMinutes(5)
            );
        }
    }

    // Remaining lock time
    public long getRemainingLockSeconds() {

        if (!isLocked()) {
            return 0;
        }

        return Duration.between(
                Instant.now(),
                lockUntil
        ).getSeconds() + 1;
    }

    // Reset failed attempts
    public void resetFailedAttempts() {

        failedAttempts = 0;
        locked = false;
        lockUntil = null;
    }
}