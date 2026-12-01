import java.math.BigDecimal;
import java.math.RoundingMode;

public class ReportService {

    public void generateReport(HandoverService service) {

        if (service == null) {
            System.out.println("Unable to generate report.");
            return;
        }

        BigDecimal totalSubmitted = BigDecimal.ZERO;
        BigDecimal totalReceived = BigDecimal.ZERO;

        int confirmed = 0;
        int disputed = 0;
        int pending = 0;

        int totalHandovers = 0;

        for (Handover h : service.getAllHandovers()) {

            totalHandovers++;

            totalSubmitted = totalSubmitted.add(
                    BigDecimal.valueOf(h.getSubmittedAmount())
            );

            String status = h.getStatus();

            if ("CONFIRMED".equals(status)) {

                confirmed++;

                totalReceived = totalReceived.add(
                        BigDecimal.valueOf(h.getReceivedAmount())
                );

            } else if ("DISPUTED".equals(status)) {

                disputed++;

                totalReceived = totalReceived.add(
                        BigDecimal.valueOf(h.getReceivedAmount())
                );

            } else if ("PENDING".equals(status)) {

                pending++;
            }
        }

        BigDecimal difference =
                totalSubmitted.subtract(totalReceived);

        totalSubmitted = totalSubmitted.setScale(
                2, RoundingMode.HALF_UP
        );

        totalReceived = totalReceived.setScale(
                2, RoundingMode.HALF_UP
        );

        difference = difference.setScale(
                2, RoundingMode.HALF_UP
        );

        System.out.println("\n========================================");
        System.out.println("          CASH HANDOVER REPORT");
        System.out.println("========================================");

        System.out.println("Total Handovers: " + totalHandovers);

        System.out.println("----------------------------------------");

        System.out.printf(
                "Total Submitted: %,.2f EGP%n",
                totalSubmitted.doubleValue()
        );

        System.out.printf(
                "Total Received:  %,.2f EGP%n",
                totalReceived.doubleValue()
        );

        System.out.printf(
                "Difference:      %,.2f EGP%n",
                difference.doubleValue()
        );

        System.out.println("----------------------------------------");

        System.out.println(
                "Confirmed Handovers: " + confirmed
        );

        System.out.println(
                "Disputed Handovers:  " + disputed
        );

        System.out.println(
                "Pending Handovers:   " + pending
        );

        System.out.println("----------------------------------------");

        System.out.println(
                "Report Status: Generated Successfully"
        );

        System.out.println("========================================");
    }
}