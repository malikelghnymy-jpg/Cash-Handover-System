import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;

public class Handover {

    private int handoverId;
    private String attendantUsername;
    private int pumpNumber;

    private double submittedAmount;
    private double receivedAmount;

    private String status;
    private LocalDateTime dateTime;

    private static final double MAX_AMOUNT = 1000000;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    // New handover
    public Handover(
            int handoverId,
            String attendantUsername,
            int pumpNumber,
            double submittedAmount) {

        this(
                handoverId,
                attendantUsername,
                pumpNumber,
                submittedAmount,
                0,
                "PENDING",
                LocalDateTime.now()
        );
    }

    // Load existing handover
    public Handover(
            int handoverId,
            String attendantUsername,
            int pumpNumber,
            double submittedAmount,
            double receivedAmount,
            String status,
            LocalDateTime dateTime) {

        if (handoverId <= 0
                || attendantUsername == null
                || attendantUsername.isBlank()
                || attendantUsername.contains("|")
                || pumpNumber < 1
                || pumpNumber > 20
                || !Double.isFinite(submittedAmount)
                || submittedAmount <= 0
                || submittedAmount > MAX_AMOUNT
                || !Double.isFinite(receivedAmount)
                || receivedAmount < 0
                || receivedAmount > MAX_AMOUNT
                || dateTime == null
                || !isValidStatus(status)) {

            throw new IllegalArgumentException(
                    "Invalid handover data."
            );
        }

        if ("PENDING".equals(status) && receivedAmount != 0) {
            throw new IllegalArgumentException(
                    "Pending handover cannot have a received amount."
            );
        }

        if (!"PENDING".equals(status) && receivedAmount <= 0) {
            throw new IllegalArgumentException(
                    "Confirmed or disputed handover must have a received amount."
            );
        }

        this.handoverId = handoverId;
        this.attendantUsername = attendantUsername;
        this.pumpNumber = pumpNumber;
        this.submittedAmount = submittedAmount;
        this.receivedAmount = receivedAmount;
        this.status = status;
        this.dateTime = dateTime;
    }

    private boolean isValidStatus(String status) {

        return "PENDING".equals(status)
                || "CONFIRMED".equals(status)
                || "DISPUTED".equals(status);
    }

    public int getHandoverId() {
        return handoverId;
    }

    public String getAttendantUsername() {
        return attendantUsername;
    }

    public int getPumpNumber() {
        return pumpNumber;
    }

    public double getSubmittedAmount() {
        return submittedAmount;
    }

    public double getReceivedAmount() {
        return receivedAmount;
    }

    public String getStatus() {
        return status;
    }

    public String getDateTime() {
        return dateTime.format(FORMATTER);
    }

    public LocalDateTime getRawDateTime() {
        return dateTime;
    }

    // Confirm handover
    public boolean confirmHandover(double receivedAmount) {

        if (!"PENDING".equals(status)) {
            return false;
        }

        if (!Double.isFinite(receivedAmount)
                || receivedAmount <= 0
                || receivedAmount > MAX_AMOUNT) {

            return false;
        }

        this.receivedAmount = receivedAmount;

        BigDecimal submitted =
                BigDecimal.valueOf(submittedAmount);

        BigDecimal received =
                BigDecimal.valueOf(receivedAmount);

        if (submitted.compareTo(received) == 0) {
            status = "CONFIRMED";
        } else {
            status = "DISPUTED";
        }

        return true;
    }

    // Restore pending state if saving fails
    void restorePending() {
        receivedAmount = 0;
        status = "PENDING";
    }

    // Display handover
    public void displayHandover() {

        System.out.println("------------------------------");

        System.out.println("Handover ID: " + handoverId);
        System.out.println("Attendant: " + attendantUsername);
        System.out.println("Pump Number: " + pumpNumber);

        System.out.printf(
                "Submitted: %,.2f EGP%n",
                submittedAmount
        );

        System.out.printf(
                "Received: %,.2f EGP%n",
                receivedAmount
        );

        System.out.println("Status: " + status);
        System.out.println("Date: " + getDateTime());

        System.out.println("------------------------------");
    }
}