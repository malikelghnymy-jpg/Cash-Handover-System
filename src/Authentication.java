import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

class Authentication {

    private static final String FILE_NAME = "users.txt";
    private final ArrayList<User> users = new ArrayList<>();

    public Authentication() {
        Path file = Path.of(FILE_NAME);

        if (Files.exists(file)) {
            loadUsers();

            if (users.isEmpty()) {
                System.out.println(
                    "Warning: No valid users were loaded. Check users.txt."
                );
            }
        } else {
            createDefaultUsers();
            saveUsers();
        }
    }

    private void createDefaultUsers() {
        users.add(new User("manager", "Manager123", "MANAGER"));
        users.add(new User("attendant", "Attendant123", "ATTENDANT"));
    }

    public User login(String username, String password) {

        if (username == null || password == null) {
            System.out.println("Username and password are required.");
            return null;
        }

        User user = findUser(username.trim());

        if (user == null) {
            System.out.println("Invalid username or password.");
            return null;
        }

        if (user.isLocked()) {
            long remaining = user.getRemainingLockSeconds();

            System.out.println(
                "Account is locked. Try again in "
                + (remaining / 60) + " minute(s) and "
                + (remaining % 60) + " second(s)."
            );

            saveUsers();
            return null;
        }

        if (user.verifyPassword(password)) {

            user.resetFailedAttempts();

            if (user.needsUpgrade()) {
                user.upgradePassword(password);
                System.out.println(
                    "Password security upgraded successfully."
                );
            }

            saveUsers();

            System.out.println("Login successful!");
            return user;
        }

        user.increaseFailedAttempts();

        if (user.isLocked()) {
            System.out.println(
                "Account locked for 5 minutes after 3 failed attempts."
            );
        } else {
            System.out.println("Invalid username or password.");
            System.out.println(
                "Failed attempts: " + user.getFailedAttempts() + "/3"
            );
        }

        saveUsers();
        return null;
    }

    public boolean createAttendantAccount(
            String username, String password) {

        if (username == null || password == null) {
            System.out.println("Username and password are required.");
            return false;
        }

        username = username.trim();

        if (username.isEmpty() || username.contains("|")) {
            System.out.println("Invalid username.");
            return false;
        }

        if (findUser(username) != null) {
            System.out.println("Username already exists.");
            return false;
        }

        if (!isStrongPassword(password)) {
            System.out.println(
                "Password must be at least 8 characters and contain "
                + "one uppercase letter and one digit."
            );
            return false;
        }

        User newUser = new User(username, password, "ATTENDANT");
        users.add(newUser);

        if (!saveUsers()) {
            users.remove(newUser);
            System.out.println("Could not save the new account.");
            return false;
        }

        System.out.println("Attendant account created successfully.");
        return true;
    }

    private boolean isStrongPassword(String password) {

        if (password.length() < 8 || password.contains("|")) {
            return false;
        }

        boolean hasUppercase = false;
        boolean hasDigit = false;

        for (char character : password.toCharArray()) {

            if (Character.isUpperCase(character)) {
                hasUppercase = true;
            }

            if (Character.isDigit(character)) {
                hasDigit = true;
            }
        }

        return hasUppercase && hasDigit;
    }

    private User findUser(String username) {

        for (User user : users) {

            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }

        return null;
    }

    private void loadUsers() {

        Path file = Path.of(FILE_NAME);
        Set<String> usernames = new HashSet<>();

        try (BufferedReader reader =
                 Files.newBufferedReader(file, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                try {
                    String[] parts = line.split("\\|", -1);

                    if (parts.length != 4 && parts.length != 6) {
                        continue;
                    }

                    String username = parts[0].trim();
                    String salt = parts[1];
                    String passwordHash = parts[2];
                    String role = parts[3].trim().toUpperCase();

                    if (username.isEmpty()
                            || salt.isEmpty()
                            || passwordHash.isEmpty()
                            || username.contains("|")) {
                        continue;
                    }

                    if (!role.equals("MANAGER")
                            && !role.equals("ATTENDANT")) {
                        continue;
                    }

                    if (!usernames.add(username.toLowerCase())) {
                        continue;
                    }

                    User user;

                    if (parts.length == 4) {

                        user = new User(
                            username,
                            salt,
                            passwordHash,
                            role
                        );

                    } else {

                        int failedAttempts =
                            Integer.parseInt(parts[4]);

                        String lockUntil = parts[5].isEmpty()
                            ? null
                            : parts[5];

                        if (failedAttempts < 0 || failedAttempts > 3) {
                            continue;
                        }

                        user = new User(
                            username,
                            salt,
                            passwordHash,
                            role,
                            failedAttempts,
                            lockUntil
                        );
                    }

                    users.add(user);

                } catch (Exception e) {
                    System.out.println(
                        "Warning: Skipped an invalid user record."
                    );
                }
            }

        } catch (IOException e) {
            System.out.println(
                "Error loading users: " + e.getMessage()
            );
        }
    }

    private boolean saveUsers() {

        Path file = Path.of(FILE_NAME);

        Path tempFile = Path.of(
            FILE_NAME + "." + UUID.randomUUID() + ".tmp"
        );

        try {

            try (BufferedWriter writer =
                     Files.newBufferedWriter(
                         tempFile,
                         StandardCharsets.UTF_8)) {

                for (User user : users) {

                    writer.write(
                        user.getUsername() + "|"
                        + user.getSalt() + "|"
                        + user.getPasswordHash() + "|"
                        + user.getRole() + "|"
                        + user.getFailedAttempts() + "|"
                        + user.getLockUntilStorage()
                    );

                    writer.newLine();
                }
            }

            try {

                Files.move(
                    tempFile,
                    file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );

            } catch (IOException atomicMoveError) {

                Files.move(
                    tempFile,
                    file,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

            return true;

        } catch (IOException e) {

            System.out.println(
                "Error saving users: " + e.getMessage()
            );

            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException ignored) {
                // Temporary-file cleanup is best effort.
            }

            return false;
        }
    }
}