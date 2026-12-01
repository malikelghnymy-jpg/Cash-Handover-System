# Cash Handover System

A Java-based application designed to manage cash handover operations between fuel station attendants and managers.

## Features

- User authentication and role-based access.
- Manager and Attendant accounts.
- Secure password hashing using PBKDF2.
- Account lockout after repeated failed login attempts.
- Cash handover submission and tracking.
- Manager handover confirmation.
- Financial reports.
- Persistent file storage.

## Technologies Used

- Java
- Object-Oriented Programming (OOP)
- PBKDF2 Password Hashing
- File Handling
- BigDecimal

## Requirements

- Java JDK 17 or later.
- Windows, Linux, or macOS.

## Installation and Running

1. Download or clone this repository.
2. Open a terminal in the project directory.
3. Compile the Java source files:

```bash
javac -encoding UTF-8 -d build src/*.java
```

4. Run the application:

```bash
java -cp build Main
```

## Login Instructions

When the application runs for the first time, it automatically creates two default accounts if no users.txt file exists.

### Default Manager Account

- Username: `manager`
- Password: `Manager123`

### Default Attendant Account

- Username: `attendant`
- Password: `Attendant123`

Enter the username and password when the login screen appears.

## How to Use the System

### 1. Manager Operations

After logging in with a Manager account, the following menu appears:

1. View All Handovers
   - Displays all submitted cash handovers.

2. Confirm Handover
   - Enter the Handover ID.
   - Enter the received cash amount.
   - The system processes the confirmation.

3. View Reports
   - Generates financial reports about cash handover operations.

4. Manage Attendant Accounts
   - Allows the Manager to create new Attendant accounts.
   - Enter a username and password.
   - Passwords must contain at least 8 characters, one uppercase letter, and one digit.

5. Logout
   - Logs out the Manager.

### 2. Attendant Operations

After logging in with an Attendant account, the following menu appears:

1. Submit Cash Handover
   - Enter the pump number.
   - Enter the cash amount.
   - The system creates a handover record and generates a Handover ID.

2. View My Handovers
   - Displays the handovers submitted by the logged-in Attendant.

3. Logout
   - Logs out the Attendant.

## Data Storage

The application stores user accounts and handover records locally using:

- `users.txt`
- `handovers.txt`

These files are generated locally when the application runs. They are excluded from the Git repository.

## Project Structure

```text
Cash-Handover-System/
│
├── src/
│   ├── Main.java
│   ├── User.java
│   ├── Authentication.java
│   ├── Handover.java
│   ├── HandoverService.java
│   └── ReportService.java
│
├── Cash_Handover_System.pptx
├── README.md
└── .gitignore
```

## Academic Project

Developed as part of the CN4001 Software Development course.
