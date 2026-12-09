# Hospital Management System (Java Swing + MySQL + JDBC)

## PART 1: Project Overview
A desktop application that manages **patients, doctors, appointments, medical records and billing** in one place.
Tech: Java 17, Swing, MySQL 8, JDBC, Maven. Built to run in VS Code on Windows.

**Default login:** username `admin`, password `admin123`

## PART 2: Folder Structure
```
HospitalManagementSystem/
├── pom.xml
├── README.md
├── database/hospital_management.sql
└── src/main/java/hospital/
    ├── Main.java                 entry point
    ├── DatabaseConnection.java   JDBC connection (edit user/password here)
    ├── HospitalService.java      all SQL (PreparedStatement) operations
    ├── LoginFrame.java           login screen
    ├── Dashboard.java            sidebar + statistics + screen switching
    ├── Displayable.java          interface (getSummary)
    ├── Refreshable.java          interface (refresh)
    ├── Person.java               abstract parent of Patient and Doctor
    ├── Patient.java / Doctor.java / Appointment.java / MedicalRecord.java / Bill.java   model classes
    ├── UI.java                   shared colours, fonts, helper methods
    ├── BasePanel.java            abstract parent of the 5 module screens
    └── PatientPanel / DoctorPanel / AppointmentPanel / MedicalRecordPanel / BillingPanel .java
```
`pom.xml` (Java 17, `mysql-connector-j` 8.3.0 as the only dependency, `exec-maven-plugin` to run) and
`database/hospital_management.sql` (6 tables + sample data) are the files in this project folder.

## PART 6: VS Code Setup (Windows)
1. **JDK 17** – download "Temurin 17 (LTS), Windows x64 MSI" from adoptium.net. In the installer enable *Set JAVA_HOME variable* and *Add to PATH*. Verify in a new Command Prompt: `java -version` and `javac -version` (both 17).
   Manual fallback: *Start → Edit the system environment variables → Environment Variables* → add `JAVA_HOME = C:\Program Files\Eclipse Adoptium\jdk-17...` and add `%JAVA_HOME%\bin` to `Path`.
2. **VS Code** – install from code.visualstudio.com.
3. **Extension Pack for Java** – Extensions icon (Ctrl+Shift+X) → search "Extension Pack for Java" (Microsoft) → Install. It already includes *Maven for Java*.
4. **Maven** – the extension pack can run Maven through its own wrapper, but for terminal commands install Maven: download the binary zip from maven.apache.org, extract to `C:\maven`, add `C:\maven\bin` to `Path`, check with `mvn -version`.
5. **MySQL 8** – download *MySQL Installer for Windows* (dev.mysql.com), choose *Server only* (or Developer Default for Workbench), set a **root password** (remember it), keep port 3306, run as a Windows service.

## PART 7: MySQL Configuration & Database Connection
1. Open *MySQL 8.0 Command Line Client*, enter the root password, then run (use your real path):
   ```sql
   SOURCE C:/Users/YourName/Desktop/HospitalManagementSystem/database/hospital_management.sql;
   ```
   (Or open the .sql file in MySQL Workbench and press the lightning ⚡ button.) Use forward slashes in the path.
2. Check: `USE hospital_management; SHOW TABLES;` → admin, appointments, bills, doctors, medical_records, patients.
3. Open `src/main/java/hospital/DatabaseConnection.java` and change:
   ```java
   private static final String USER = "root";
   private static final String PASSWORD = "your_mysql_password";
   ```
4. **Change the admin password** (optional, in MySQL):
   ```sql
   USE hospital_management;
   UPDATE admin SET password = SHA2('MyNewPassword', 256) WHERE username = 'admin';
   ```
   Passwords are stored as SHA-256 hashes, not plain text.

## PART 8: How to Run
**In VS Code:** File → Open Folder → select `HospitalManagementSystem`. Wait for the "Java: Ready" status (bottom right) while Maven downloads the MySQL driver (internet needed the first time). Open `src/main/java/hospital/Main.java` and click **Run** above `main`, or press F5.

**From the terminal** (VS Code: Terminal → New Terminal, inside the project folder):
```
mvn clean compile        # compile
mvn exec:java            # run the app (compiles first if needed)
mvn clean package        # optional: builds target/HospitalManagementSystem-1.0.jar
```
Common problems: *"Cannot connect to the database"* → MySQL service not running, or wrong user/password in `DatabaseConnection.java`; *"Unknown database"* → the SQL script was not run; *red errors in VS Code* → run "Java: Clean Java Language Server Workspace" from Ctrl+Shift+P.

## PART 9: Testing
Run the app and follow the cases below (sample data from the SQL script is assumed).

| # | Test | Input | Expected result |
|---|------|-------|-----------------|
| 1 | Admin login (valid) | admin / admin123 | Dashboard opens with welcome message and counts (5 patients, 4 doctors, 3 appointments, 2 bills). |
| 1b | Admin login (invalid) | admin / wrong | "Incorrect username or password." stays on login. Empty fields → "Please enter both…". |
| 2 | Register patient | Name `Neha Gupta`, Age `30`, Female, Phone `9876501234`, Address `Pune`, History `None` → Register | "Patient registered successfully"; new row with ID 6. Phone `123` → "must contain exactly 10 digits"; Age `abc` → age error. |
| 3 | Add doctor | `Dr. Meera Iyer`, `Dermatology`, `9000000005`, Available → Add Doctor | Success message; appears in table with ID 5. |
| 4 | Book appointment | Patient ID `1`, doctor `Dr. Anjali Mehta`, date `2026-12-20`, time `15:30` | "Appointment booked"; row status Booked. Patient ID `999` → "does not exist". Same doctor/date/time again → "already has an appointment". Date `2020-01-01` → past-date error. Unavailable doctors are not in the list. |
| 4b | Cancel appointment | Select appointment, Cancel Selected, Yes | "Appointment cancelled"; status becomes Cancelled. |
| 5 | Add medical record | Patient ID `1`, Diagnosis `Fever`, Medicines `Paracetamol`, Treatment `Rest`, date today | "Medical record added". Search Patient ID `1` shows only patient 1's records. |
| 6 | Generate bill | Patient ID `2`, Consultation `500`, Medicine `250`, Other `100`, Unpaid | TOTAL AMOUNT label shows `850.00` while typing; bill saved with total 850.00. Select the bill, status Paid → Set Selected Bill Status → status becomes Paid. Charge `-5` or `abc` → error. |
| 7 | Search patients | Search `Priya`, then `3` | Only Priya Nair; then only Amit Verma (by ID). Show All restores the list. |
| 8 | Update patient | Click row 1, change phone to `9999988888`, Update | "Patient details updated"; table shows new phone. |
| 9 | Delete record | Select a patient, Delete, click Yes | Confirmation shown first; patient removed (their appointments/records/bills too). Click No → nothing happens. Doctors can be deleted the same way. |
| 10 | Logout | Sidebar → Logout → Yes | Returns to login screen; closing the window ends the program. |

## PART 10: College Project Report

**1. Title:** Hospital Management System using Java Swing and MySQL

**2. Abstract:** This project is a desktop application that automates the day-to-day work of a hospital: registering patients and doctors, booking appointments, storing medical records and generating bills. It is built with Java Swing for the interface, JDBC for connectivity and MySQL for permanent storage, following an object-oriented, modular design.

**3. Introduction:** Hospitals handle large amounts of information every day. A computerised system makes storage, searching and updating of this information fast and reliable. This project provides an administrator-operated system with a graphical interface that needs no web server.

**4. Problem Statement:** Manual, paper-based hospital records are slow to search, easy to lose, prone to errors and hard to keep consistent (for example, appointments for patients who are not registered, or wrong bill totals).

**5. Objectives:** (a) Secure administrator login; (b) manage patients and doctors (add, search, update, delete); (c) book and cancel appointments with validation; (d) maintain medical history; (e) generate bills with automatic totals; (f) store all data permanently in MySQL; (g) demonstrate core OOP concepts.

**6. Existing System:** Registers and files maintained by hand, or scattered spreadsheets. Disadvantages: duplication, no validation, slow search, no automatic calculation, poor security.

**7. Proposed System:** A single desktop application with a login, dashboard and five modules sharing one MySQL database with primary/foreign keys, so data stays consistent (e.g. a bill can only exist for a registered patient).

**8. Requirements:**
- Hardware: any PC with 4 GB RAM (8 GB recommended), 1 GB free disk, 1366×768 display.
- Software: Windows 10/11, JDK 17, MySQL 8, Maven 3.9+, VS Code with Extension Pack for Java, MySQL Connector/J 8.3.

**9. System Architecture:** Three layers – *Presentation* (Swing screens), *Service/Business* (`HospitalService`, model classes), *Data* (JDBC + MySQL). See the diagram in Part 11.

**10. Module Descriptions:**
- *Login:* validates the username and SHA-256 hashed password against the `admin` table; logout returns to the login screen.
- *Dashboard:* welcome message, live counts of patients, doctors, appointments, bills, sidebar navigation.
- *Patients:* register (auto ID), search by ID/name, update, delete with confirmation, JTable display.
- *Doctors:* add, search (ID/name/specialization), update, delete, availability status.
- *Appointments:* book for an existing patient and an available doctor with date/time, blocks past dates and double booking, search by patient ID, cancel.
- *Medical Records:* diagnosis, medicines, treatment, consultation date; search history by patient ID.
- *Billing:* consultation + medicine + other charges, automatic total, auto bill ID, Paid/Unpaid status, bill history.

**11. Database Design:** Database `hospital_management` with tables `admin`, `patients`, `doctors`, `appointments`, `medical_records`, `bills`. Each has an auto-increment primary key. `appointments`, `medical_records` and `bills` reference `patients` (and `appointments` also `doctors`) by foreign keys with `ON DELETE CASCADE`. ER diagram in Part 11.

**12. Java Concepts Used:**
| Concept | Where |
|---|---|
| Classes/Objects, Constructors | all model classes; overloaded constructors in `Patient`, `Bill` |
| Encapsulation | private fields + getters/setters in model classes |
| Inheritance | `Patient`, `Doctor` extend `Person`; all module screens extend `BasePanel` |
| Polymorphism | `getRole()`/`getSummary()` overridden; `Refreshable` screens called through one interface |
| Abstraction/Interfaces | abstract `Person`, abstract `BasePanel`, interfaces `Displayable`, `Refreshable` |
| Exception handling | `try/catch/finally`, try-with-resources, `SQLException`, `NumberFormatException`, `DateTimeParseException` |
| Collections | `ArrayList`/`List` for query results, `LinkedHashMap` of screens |
| Loops/conditions | result-set loops, validation `if` statements, `switch` |
| JDBC / DB operations | `DatabaseConnection`, `HospitalService` with `PreparedStatement` (INSERT, SELECT, UPDATE, DELETE, JOIN) |
| Event handling | `ActionListener` (anonymous class and lambdas), `DocumentListener`, `ListSelectionListener` |

**13. Advantages:** easy to use; no internet needed; data validated and permanently stored; SQL-injection safe (PreparedStatement); modular, easy to extend; hashed passwords.

**14. Limitations:** single admin role; one desktop installation; no printing/PDF export of bills; no appointment reminders; date and time typed as text.

**15. Future Enhancements:** multiple user roles (doctor, receptionist), date-picker widgets, PDF bills, email/SMS reminders, reports and charts, cloud database, patient self-service web portal.

**16. Conclusion:** The system meets all listed objectives and demonstrates object-oriented programming, GUI development and database connectivity in a practical, real-world application.

## PART 11: Diagrams and Viva Questions

### System Architecture
```mermaid
flowchart TD
    A[Admin] --> B[LoginFrame]
    B --> C[Dashboard]
    C --> P1[PatientPanel]
    C --> P2[DoctorPanel]
    C --> P3[AppointmentPanel]
    C --> P4[MedicalRecordPanel]
    C --> P5[BillingPanel]
    P1 & P2 & P3 & P4 & P5 --> S[HospitalService]
    B --> S
    S --> D[DatabaseConnection - JDBC]
    D --> M[(MySQL: hospital_management)]
```

### ER Diagram
```mermaid
erDiagram
    ADMIN {
        int admin_id PK
        string username
        string password
        string full_name
    }
    PATIENTS ||--o{ APPOINTMENTS : books
    DOCTORS ||--o{ APPOINTMENTS : attends
    PATIENTS ||--o{ MEDICAL_RECORDS : has
    PATIENTS ||--o{ BILLS : pays
    PATIENTS {
        int patient_id PK
        string name
        int age
        string gender
        string phone
        string address
        text medical_history
    }
    DOCTORS {
        int doctor_id PK
        string name
        string specialization
        string phone
        enum availability
    }
    APPOINTMENTS {
        int appointment_id PK
        int patient_id FK
        int doctor_id FK
        date appointment_date
        time appointment_time
        enum status
    }
    MEDICAL_RECORDS {
        int record_id PK
        int patient_id FK
        string diagnosis
        string medicines
        string treatment
        date consultation_date
    }
    BILLS {
        int bill_id PK
        int patient_id FK
        decimal consultation_charge
        decimal medicine_charge
        decimal other_charge
        decimal total_amount
        enum payment_status
        date bill_date
    }
```

### Viva Questions
1. **What is JDBC?** Java Database Connectivity – an API (`java.sql`) that lets Java programs connect to a database, run SQL and read results.
2. **Why PreparedStatement instead of Statement?** It uses `?` placeholders, so user input is never joined into SQL text – this prevents SQL injection – and it is precompiled, so repeated queries are faster.
3. **Where is encapsulation used?** Model classes keep fields `private` and expose them via getters/setters, e.g. `Patient.getAge()`.
4. **Which classes show inheritance?** `Patient` and `Doctor` extend abstract `Person`; the five module screens extend `BasePanel` which extends `JPanel`.
5. **Give an example of polymorphism.** `getRole()` returns "Patient" or "Doctor" depending on the object; `Dashboard` calls `refresh()` on every screen through the `Refreshable` interface without knowing the concrete class.
6. **Abstract class vs interface?** An abstract class can hold fields and partial code (`Person`) and a class extends only one; an interface (`Displayable`) defines a contract and a class can implement many.
7. **How are patient IDs generated?** The column is `AUTO_INCREMENT PRIMARY KEY`, so MySQL assigns a unique ID automatically.
8. **What is a foreign key and why used?** A column referring to another table's primary key (e.g. `appointments.patient_id`). It stops appointments for non-existent patients and, with `ON DELETE CASCADE`, removes dependent rows when a patient is deleted.
9. **How does event handling work in Swing?** A component fires an event; a registered listener (`ActionListener.actionPerformed`) runs, e.g. the Register button calls `addPatient()`.
10. **How is the bill total calculated?** `Bill` adds consultation + medicine + other charges; `BillingPanel` updates the label live through a `DocumentListener`.
11. **How are exceptions handled?** `SQLException` is caught in every screen and shown in an error dialog; invalid numbers/dates are caught with `NumberFormatException`/`DateTimeParseException`; try-with-resources closes connections automatically.
12. **How are passwords protected?** Stored as SHA-256 hashes (`SHA2(password,256)`) and compared in SQL, so plain passwords are never stored.
13. **What does Maven do here?** It downloads the MySQL driver from `pom.xml`, compiles the code with Java 17 and can run the app with `mvn exec:java`.
14. **Why a separate `HospitalService` class?** It keeps SQL out of the GUI code (separation of concerns), making the code easier to read, test and change.
