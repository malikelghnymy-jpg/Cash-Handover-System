import java.util.Scanner;

class Main {

    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {

        Authentication auth = new Authentication();
        HandoverService service = new HandoverService();
        ReportService reportService = new ReportService();

        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("       CASH HANDOVER SYSTEM");
            System.out.println("================================");

            System.out.println("\n--------- LOGIN ---------");

            System.out.print("Username: ");
            String username = input.nextLine();

            System.out.print("Password: ");
            String password = input.nextLine();

            User user = auth.login(username, password);

            if (user == null) {
                System.out.println("Login failed. Try again.\n");
                continue;
            }

            // Login successful is already printed in Authentication.java
            System.out.println("Welcome, " + user.getUsername());

            if (user.getRole().equals("MANAGER")) {
                managerMenu(service, reportService, auth);
            } else if (user.getRole().equals("ATTENDANT")) {
                attendantMenu(service, user);
            } else {
                System.out.println("Invalid user role.");
            }
        }

        input.close();
    }

    // Manager Menu
    public static void managerMenu(
            HandoverService service,
            ReportService reportService,
            Authentication auth) {

        boolean loggedIn = true;

        while (loggedIn) {

            System.out.println("\n========= MANAGER MENU =========");
            System.out.println("1. View All Handovers");
            System.out.println("2. Confirm Handover");
            System.out.println("3. View Reports");
            System.out.println("4. Manage Attendant Accounts");
            System.out.println("5. Logout");
            System.out.print("Choose an option: ");

            int choice = readInt();

            switch (choice) {

                case 1:
                    service.viewAllHandovers();
                    break;

                case 2:
                    System.out.print("Enter Handover ID: ");
                    int id = readInt();

                    System.out.print("Enter Received Amount: ");
                    double amount = readDouble();

                    if (amount < 0 || !Double.isFinite(amount)) {
                        System.out.println("Invalid received amount.");
                        break;
                    }

                    service.confirmHandover(id, amount);
                    break;

                case 3:
                    reportService.generateReport(service);
                    break;

                case 4:
                    System.out.println("\n--- CREATE ATTENDANT ACCOUNT ---");

                    System.out.print("Enter New Username: ");
                    String newUsername = input.nextLine();

                    System.out.print("Enter New Password: ");
                    String newPassword = input.nextLine();

                    auth.createAttendantAccount(
                            newUsername, newPassword
                    );
                    break;

                case 5:
                    loggedIn = false;
                    System.out.println("Manager logged out.");
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    // Attendant Menu
    public static void attendantMenu(
            HandoverService service, User user) {

        boolean loggedIn = true;

        while (loggedIn) {

            System.out.println("\n======== ATTENDANT MENU ========");
            System.out.println("1. Submit Cash Handover");
            System.out.println("2. View My Handovers");
            System.out.println("3. Logout");
            System.out.print("Choose an option: ");

            int choice = readInt();

            switch (choice) {

                case 1:
                    System.out.print("Enter Pump Number: ");
                    int pump = readInt();

                    System.out.print("Enter Cash Amount: ");
                    double amount = readDouble();

                    if (amount <= 0 || !Double.isFinite(amount)) {
                        System.out.println("Invalid cash amount.");
                        break;
                    }

                    service.submitHandover(
                            user.getUsername(), pump, amount
                    );
                    break;

                case 2:
                    service.viewMyHandovers(user.getUsername());
                    break;

                case 3:
                    loggedIn = false;
                    System.out.println("Attendant logged out.");
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    // Read integer safely
    public static int readInt() {

        while (true) {
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid whole number: ");
            }
        }
    }

    // Read decimal number safely
    public static double readDouble() {

        while (true) {
            try {
                double value = Double.parseDouble(input.nextLine().trim());

                if (!Double.isFinite(value)) {
                    System.out.print("Please enter a valid amount: ");
                    continue;
                }

                return value;

            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid amount: ");
            }
        }
    }
}