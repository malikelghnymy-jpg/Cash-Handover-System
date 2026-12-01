import java.util.ArrayList;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.UUID;

public class HandoverService {

    private final ArrayList<Handover> handovers;

    private int nextId;

    private static final String FILE_NAME = "handovers.txt";
    private static final double MAX_AMOUNT = 1000000;

    public HandoverService() {

        handovers = new ArrayList<>();
        nextId = 1;

        loadHandovers();
    }

    // Save handovers safely
    private boolean saveHandovers() {

        Path target = Paths.get(FILE_NAME);

        Path temporary = Paths.get(
                FILE_NAME + "." + UUID.randomUUID() + ".tmp"
        );

        try {

            try (BufferedWriter writer = Files.newBufferedWriter(
                    temporary,
                    StandardCharsets.UTF_8)) {

                for (Handover h : handovers) {

                    writer.write(
                            h.getHandoverId() + "|"
                            + h.getAttendantUsername() + "|"
                            + h.getPumpNumber() + "|"
                            + h.getSubmittedAmount() + "|"
                            + h.getReceivedAmount() + "|"
                            + h.getStatus() + "|"
                            + h.getRawDateTime()
                    );

                    writer.newLine();
                }
            }

            try {

                Files.move(
                        temporary,
                        target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                        temporary,
                        target,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error saving handovers: " + e.getMessage()
            );

            try {
                Files.deleteIfExists(temporary);
            } catch (IOException ignored) {
                // Temporary file cleanup is best effort.
            }

            return false;
        }
    }

    // Load saved handovers
    private void loadHandovers() {

        Path file = Paths.get(FILE_NAME);

        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                file,
                StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                try {

                    String[] data = line.split("\\|", -1);

                    if (data.length != 7) {
                        continue;
                    }

                    int id = Integer.parseInt(data[0]);

                    if (id <= 0 || id == Integer.MAX_VALUE) {
                        continue;
                    }

                    Handover h = new Handover(
                            id,
                            data[1],
                            Integer.parseInt(data[2]),
                            Double.parseDouble(data[3]),
                            Double.parseDouble(data[4]),
                            data[5],
                            LocalDateTime.parse(data[6])
                    );

                    // Prevent duplicate IDs
                    if (findHandover(id) != null) {
                        continue;
                    }

                    handovers.add(h);

                    if (id >= nextId) {
                        nextId = id + 1;
                    }

                } catch (Exception e) {

                    System.out.println(
                            "Warning: Skipping an invalid handover record."
                    );
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Error loading handovers: " + e.getMessage()
            );
        }
    }

    // Submit handover
    public void submitHandover(
            String attendant,
            int pump,
            double amount) {

        if (attendant == null
                || attendant.isBlank()
                || attendant.contains("|")) {

            System.out.println("Invalid attendant username.");
            return;
        }

        attendant = attendant.trim();

        if (pump < 1 || pump > 20) {

            System.out.println("Invalid pump number.");
            return;
        }

        if (!Double.isFinite(amount)
                || amount <= 0
                || amount > MAX_AMOUNT) {

            System.out.println("Invalid cash amount.");
            return;
        }

        if (nextId <= 0 || nextId == Integer.MAX_VALUE) {

            System.out.println(
                    "Unable to create a new handover ID."
            );

            return;
        }

        Handover handover;

        try {

            handover = new Handover(
                    nextId,
                    attendant,
                    pump,
                    amount
            );

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Unable to create handover: " + e.getMessage()
            );

            return;
        }

        handovers.add(handover);

        if (!saveHandovers()) {

            handovers.remove(handover);

            System.out.println(
                    "Handover submission failed."
            );

            return;
        }

        System.out.println(
                "Handover submitted successfully!"
        );

        System.out.println(
                "Your Handover ID is: " + nextId
        );

        nextId++;
    }

    // View all handovers
    public void viewAllHandovers() {

        if (handovers.isEmpty()) {

            System.out.println(
                    "No handover records found."
            );

            return;
        }

        for (Handover h : handovers) {
            h.displayHandover();
        }
    }

    // View attendant handovers
    public void viewMyHandovers(String username) {

        if (username == null || username.isBlank()) {

            System.out.println("Invalid username.");
            return;
        }

        boolean found = false;

        for (Handover h : handovers) {

            if (h.getAttendantUsername().equalsIgnoreCase(username.trim())) {

                h.displayHandover();
                found = true;
            }
        }

        if (!found) {

            System.out.println(
                    "No records found for this attendant."
            );
        }
    }

    // Find handover
    public Handover findHandover(int id) {

        for (Handover h : handovers) {

            if (h.getHandoverId() == id) {
                return h;
            }
        }

        return null;
    }

    // Confirm handover
    public void confirmHandover(
            int id,
            double receivedAmount) {

        Handover h = findHandover(id);

        if (h == null) {

            System.out.println(
                    "Handover ID not found."
            );

            return;
        }

        if (!Double.isFinite(receivedAmount)
                || receivedAmount <= 0
                || receivedAmount > MAX_AMOUNT) {

            System.out.println(
                    "Invalid received amount."
            );

            return;
        }

        if (!"PENDING".equals(h.getStatus())) {

            System.out.println(
                    "This handover has already been processed."
            );

            return;
        }

        if (!h.confirmHandover(receivedAmount)) {

            System.out.println(
                    "Unable to process handover."
            );

            return;
        }

        if (!saveHandovers()) {

            h.restorePending();

            System.out.println(
                    "Handover confirmation failed."
            );

            return;
        }

        System.out.println(
                "Handover processed successfully!"
        );

        System.out.println(
                "Final Status: " + h.getStatus()
        );
    }

    // Return a copy of all handovers
    public ArrayList<Handover> getAllHandovers() {

        return new ArrayList<>(handovers);
    }
}