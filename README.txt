HOSPITAL MANAGEMENT SYSTEM - MATCHED TO YOUR HospitalDB SCHEMA

This Java project is written for the exact table and column names in the SQL you shared:
Patient(patient_id, name, age, phone)
Doctor(doctor_id, name, specialization, fee)
Appointment(appointment_id, patient_id, doctor_id, appointment_date)
Billing(bill_id, patient_id, consultation_fee, medicine_charges, total_amount)

SETUP
1. Create the HospitalDB database and four tables by executing your SQL script in MySQL Workbench.
2. Open this extracted folder in VS Code.
3. Install JDK 8+ and the VS Code Extension Pack for Java.
4. Download MySQL Connector/J and place the JAR file in this project's lib folder.
5. Open src/HospitalManagementSystem.java and replace YOUR_MYSQL_PASSWORD with your MySQL root password.
6. Ensure MySQL Server is running.
7. Open the Java file and click Run.

CONNECTION SETTINGS
URL: jdbc:mysql://localhost:3306/HospitalDB
USER: root
PASSWORD: YOUR_MYSQL_PASSWORD

IMPORTANT SCHEMA NOTES
- Your Appointment table stores only a date, not appointment time or status. Therefore, update changes the date and cancel deletes the appointment row.
- Your Billing table has no appointment_id and no doctor_id. Therefore, the bill is connected to a patient only; the user enters consultation fee and medicine charges when generating a bill.
- Patient and Doctor deletion may be blocked by foreign-key references. Delete linked records first if needed.
- For a real hospital system, consider adding appointment status/time and an appointment_id foreign key to Billing.
