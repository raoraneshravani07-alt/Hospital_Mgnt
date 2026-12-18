import java.sql.*;
import java.util.Scanner;

public class HospitalManagementSystem {
    private static final String URL = "jdbc:mysql://localhost:3306/HospitalDB";
    private static final String USER = "root";
    private static final String PASSWORD = "Shravani@123";

    private static Connection con;
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to HospitalDB successfully!");

            while (true) {
                System.out.println("\n========== HOSPITAL MANAGEMENT SYSTEM ==========");
                System.out.println("1. Patient Management");
                System.out.println("2. Doctor Management");
                System.out.println("3. Appointment Management");
                System.out.println("4. Billing Management");
                System.out.println("5. Exit");

                int choice = readInt("Enter choice: ");
                switch (choice) {
                    case 1: patientMenu(); break;
                    case 2: doctorMenu(); break;
                    case 3: appointmentMenu(); break;
                    case 4: billingMenu(); break;
                    case 5:
                        con.close();
                        System.out.println("Thank you!");
                        return;
                    default: System.out.println("Invalid choice.");
                }
            }
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Connector/J not found. Add the JDBC JAR to the project.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            System.out.println("Check that HospitalDB exists, MySQL is running, and your password is correct.");
        }
    }

    private static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                double value = Double.parseDouble(sc.nextLine().trim());
                if (value < 0) {
                    System.out.println("Amount cannot be negative.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid amount.");
            }
        }
    }

    private static String readText(String message) {
        System.out.print(message);
        return sc.nextLine().trim();
    }

    // ---------------- PATIENT MANAGEMENT ----------------

    private static void patientMenu() {
        while (true) {
            System.out.println("\n--- PATIENT MANAGEMENT ---");
            System.out.println("1. Add Patient");
            System.out.println("2. Display Patients");
            System.out.println("3. Search Patient");
            System.out.println("4. Update Patient");
            System.out.println("5. Delete Patient");
            System.out.println("6. Back");
            int ch = readInt("Choice: ");

            switch (ch) {
                case 1: addPatient(); break;
                case 2: displayPatients(); break;
                case 3: searchPatient(); break;
                case 4: updatePatient(); break;
                case 5: deletePatient(); break;
                case 6: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void addPatient() {
        String sql = "INSERT INTO Patient(name, age, phone) VALUES(?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, readText("Patient name: "));
            ps.setInt(2, readInt("Age: "));
            ps.setString(3, readText("Phone: "));
            ps.executeUpdate();
            System.out.println("Patient added successfully.");
        } catch (SQLException e) { showError(e); }
    }

    private static void displayPatients() {
        String sql = "SELECT * FROM Patient ORDER BY patient_id";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nID | Name | Age | Phone");
            while (rs.next()) {
                System.out.println(rs.getInt("patient_id") + " | " +
                    rs.getString("name") + " | " + rs.getInt("age") + " | " +
                    rs.getString("phone"));
            }
        } catch (SQLException e) { showError(e); }
    }

    private static void searchPatient() {
        int id = readInt("Enter patient ID: ");
        String sql = "SELECT * FROM Patient WHERE patient_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Patient ID: " + rs.getInt("patient_id"));
                    System.out.println("Name: " + rs.getString("name"));
                    System.out.println("Age: " + rs.getInt("age"));
                    System.out.println("Phone: " + rs.getString("phone"));
                } else System.out.println("Patient not found.");
            }
        } catch (SQLException e) { showError(e); }
    }

    private static void updatePatient() {
        int id = readInt("Patient ID to update: ");
        String sql = "UPDATE Patient SET name=?, age=?, phone=? WHERE patient_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, readText("New name: "));
            ps.setInt(2, readInt("New age: "));
            ps.setString(3, readText("New phone: "));
            ps.setInt(4, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Patient updated." : "Patient ID not found.");
        } catch (SQLException e) { showError(e); }
    }

    private static void deletePatient() {
        int id = readInt("Patient ID to delete: ");
        String sql = "DELETE FROM Patient WHERE patient_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Patient deleted." : "Patient ID not found.");
        } catch (SQLException e) {
            System.out.println("Cannot delete this patient because related appointment or billing records exist.");
            System.out.println("Database message: " + e.getMessage());
        }
    }

    // ---------------- DOCTOR MANAGEMENT ----------------

    private static void doctorMenu() {
        while (true) {
            System.out.println("\n--- DOCTOR MANAGEMENT ---");
            System.out.println("1. Add Doctor");
            System.out.println("2. Display Doctors");
            System.out.println("3. Search by Specialization");
            System.out.println("4. Update Doctor");
            System.out.println("5. Delete Doctor");
            System.out.println("6. Back");
            int ch = readInt("Choice: ");

            switch (ch) {
                case 1: addDoctor(); break;
                case 2: displayDoctors(); break;
                case 3: searchDoctor(); break;
                case 4: updateDoctor(); break;
                case 5: deleteDoctor(); break;
                case 6: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void addDoctor() {
        String sql = "INSERT INTO Doctor(name, specialization, fee) VALUES(?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, readText("Doctor name: "));
            ps.setString(2, readText("Specialization: "));
            ps.setDouble(3, readDouble("Consultation fee: "));
            ps.executeUpdate();
            System.out.println("Doctor added successfully.");
        } catch (SQLException e) { showError(e); }
    }

    private static void displayDoctors() {
        String sql = "SELECT * FROM Doctor ORDER BY doctor_id";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nID | Name | Specialization | Fee");
            while (rs.next()) {
                System.out.println(rs.getInt("doctor_id") + " | " +
                    rs.getString("name") + " | " + rs.getString("specialization") +
                    " | " + rs.getDouble("fee"));
            }
        } catch (SQLException e) { showError(e); }
    }

    private static void searchDoctor() {
        String specialization = readText("Enter specialization: ");
        String sql = "SELECT * FROM Doctor WHERE specialization LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + specialization + "%");
            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.println(rs.getInt("doctor_id") + " | " +
                        rs.getString("name") + " | " + rs.getString("specialization") +
                        " | Fee: " + rs.getDouble("fee"));
                }
                if (!found) System.out.println("No doctors found.");
            }
        } catch (SQLException e) { showError(e); }
    }

    private static void updateDoctor() {
        int id = readInt("Doctor ID to update: ");
        String sql = "UPDATE Doctor SET name=?, specialization=?, fee=? WHERE doctor_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, readText("New name: "));
            ps.setString(2, readText("New specialization: "));
            ps.setDouble(3, readDouble("New consultation fee: "));
            ps.setInt(4, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Doctor updated." : "Doctor ID not found.");
        } catch (SQLException e) { showError(e); }
    }

    private static void deleteDoctor() {
        int id = readInt("Doctor ID to delete: ");
        String sql = "DELETE FROM Doctor WHERE doctor_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Doctor deleted." : "Doctor ID not found.");
        } catch (SQLException e) {
            System.out.println("Cannot delete this doctor because appointment records refer to this doctor.");
            System.out.println("Database message: " + e.getMessage());
        }
    }

    // ---------------- APPOINTMENT MANAGEMENT ----------------

    private static void appointmentMenu() {
        while (true) {
            System.out.println("\n--- APPOINTMENT MANAGEMENT ---");
            System.out.println("1. Book Appointment");
            System.out.println("2. Display Appointments");
            System.out.println("3. Update Appointment Date");
            System.out.println("4. Cancel Appointment");
            System.out.println("5. Back");
            int ch = readInt("Choice: ");

            switch (ch) {
                case 1: bookAppointment(); break;
                case 2: displayAppointments(); break;
                case 3: updateAppointment(); break;
                case 4: cancelAppointment(); break;
                case 5: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void bookAppointment() {
        int patientId = readInt("Patient ID: ");
        int doctorId = readInt("Doctor ID: ");
        String date = readText("Appointment date (YYYY-MM-DD): ");

        String sql = "INSERT INTO Appointment(patient_id, doctor_id, appointment_date) VALUES(?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDate(3, Date.valueOf(date));
            ps.executeUpdate();
            System.out.println("Appointment booked successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date. Use YYYY-MM-DD, for example 2026-12-20.");
        } catch (SQLException e) { showError(e); }
    }

    private static void displayAppointments() {
        String sql = "SELECT a.appointment_id, p.name AS patient_name, " +
            "d.name AS doctor_name, d.specialization, a.appointment_date " +
            "FROM Appointment a " +
            "JOIN Patient p ON a.patient_id=p.patient_id " +
            "JOIN Doctor d ON a.doctor_id=d.doctor_id " +
            "ORDER BY a.appointment_date";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nAppointment ID | Patient | Doctor | Specialization | Date");
            while (rs.next()) {
                System.out.println(rs.getInt("appointment_id") + " | " +
                    rs.getString("patient_name") + " | " + rs.getString("doctor_name") +
                    " | " + rs.getString("specialization") + " | " +
                    rs.getDate("appointment_date"));
            }
        } catch (SQLException e) { showError(e); }
    }

    private static void updateAppointment() {
        int id = readInt("Appointment ID to update: ");
        String date = readText("New appointment date (YYYY-MM-DD): ");
        String sql = "UPDATE Appointment SET appointment_date=? WHERE appointment_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Appointment date updated." : "Appointment not found.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date. Use YYYY-MM-DD.");
        } catch (SQLException e) { showError(e); }
    }

    private static void cancelAppointment() {
        int id = readInt("Appointment ID to cancel: ");
        String sql = "DELETE FROM Appointment WHERE appointment_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Appointment cancelled." : "Appointment not found.");
        } catch (SQLException e) {
            System.out.println("Cannot cancel this appointment because a billing record refers to it indirectly only by patient in your schema? Check database constraints.");
            System.out.println("Database message: " + e.getMessage());
        }
    }

    // ---------------- BILLING MANAGEMENT ----------------

    private static void billingMenu() {
        while (true) {
            System.out.println("\n--- BILLING MANAGEMENT ---");
            System.out.println("1. Generate Bill");
            System.out.println("2. Display All Bills");
            System.out.println("3. Search Bill");
            System.out.println("4. Back");
            int ch = readInt("Choice: ");

            switch (ch) {
                case 1: generateBill(); break;
                case 2: displayBills(); break;
                case 3: searchBill(); break;
                case 4: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void generateBill() {
        int patientId = readInt("Patient ID: ");
        double consultationFee = readDouble("Consultation fee: ");
        double medicineCharges = readDouble("Medicine charges: ");
        double total = consultationFee + medicineCharges;

        String sql = "INSERT INTO Billing(patient_id, consultation_fee, medicine_charges, total_amount) VALUES(?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setDouble(2, consultationFee);
            ps.setDouble(3, medicineCharges);
            ps.setDouble(4, total);
            ps.executeUpdate();
            System.out.printf("Bill generated successfully. Total amount: %.2f%n", total);
        } catch (SQLException e) { showError(e); }
    }

    private static void displayBills() {
        String sql = "SELECT b.bill_id, p.name, b.consultation_fee, " +
            "b.medicine_charges, b.total_amount " +
            "FROM Billing b JOIN Patient p ON b.patient_id=p.patient_id " +
            "ORDER BY b.bill_id";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nBill ID | Patient | Consultation Fee | Medicine Charges | Total");
            while (rs.next()) {
                System.out.println(rs.getInt("bill_id") + " | " + rs.getString("name") +
                    " | " + rs.getDouble("consultation_fee") + " | " +
                    rs.getDouble("medicine_charges") + " | " + rs.getDouble("total_amount"));
            }
        } catch (SQLException e) { showError(e); }
    }

    private static void searchBill() {
        int id = readInt("Enter bill ID: ");
        String sql = "SELECT b.*, p.name AS patient_name FROM Billing b " +
            "JOIN Patient p ON b.patient_id=p.patient_id WHERE b.bill_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Bill ID: " + rs.getInt("bill_id"));
                    System.out.println("Patient: " + rs.getString("patient_name"));
                    System.out.println("Consultation fee: " + rs.getDouble("consultation_fee"));
                    System.out.println("Medicine charges: " + rs.getDouble("medicine_charges"));
                    System.out.println("Total amount: " + rs.getDouble("total_amount"));
                } else System.out.println("Bill not found.");
            }
        } catch (SQLException e) { showError(e); }
    }

    private static void showError(SQLException e) {
        System.out.println("Database operation failed: " + e.getMessage());
    }
}
