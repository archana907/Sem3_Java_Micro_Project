package hospital;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** All database operations (JDBC + PreparedStatement) live here. */
public class HospitalService {

    // ---------------- Login & dashboard ----------------

    public boolean login(String username, String password) throws SQLException {
        String sql = "SELECT 1 FROM admin WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Returns the number of rows in patients, doctors, appointments or bills. */
    public int count(String table) throws SQLException {
        String sql;
        switch (table) {
            case "patients":     sql = "SELECT COUNT(*) FROM patients"; break;
            case "doctors":      sql = "SELECT COUNT(*) FROM doctors"; break;
            case "appointments": sql = "SELECT COUNT(*) FROM appointments"; break;
            case "bills":        sql = "SELECT COUNT(*) FROM bills"; break;
            default: throw new IllegalArgumentException("Unknown table: " + table);
        }
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // ---------------- Patients ----------------

    public void addPatient(Patient p) throws SQLException {
        String sql = "INSERT INTO patients (name, age, gender, phone, address, medical_history) VALUES (?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getGender());
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getAddress());
            ps.setString(6, p.getMedicalHistory());
            ps.executeUpdate();
        }
    }

    public void updatePatient(Patient p) throws SQLException {
        String sql = "UPDATE patients SET name=?, age=?, gender=?, phone=?, address=?, medical_history=? WHERE patient_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getGender());
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getAddress());
            ps.setString(6, p.getMedicalHistory());
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        }
    }

    public void deletePatient(int id) throws SQLException {
        String sql = "DELETE FROM patients WHERE patient_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** keyword = null/blank returns all patients; otherwise searches by ID or name. */
    public List<Patient> getPatients(String keyword) throws SQLException {
        boolean filter = keyword != null && !keyword.isBlank();
        String sql = "SELECT * FROM patients" + (filter ? " WHERE patient_id = ? OR name LIKE ?" : "")
                + " ORDER BY patient_id";
        List<Patient> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (filter) {
                ps.setInt(1, idOrMinusOne(keyword));
                ps.setString(2, "%" + keyword.trim() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Patient(rs.getInt("patient_id"), rs.getString("name"), rs.getInt("age"),
                            rs.getString("gender"), rs.getString("phone"), rs.getString("address"),
                            rs.getString("medical_history")));
                }
            }
        }
        return list;
    }

    public boolean patientExists(int id) throws SQLException {
        String sql = "SELECT 1 FROM patients WHERE patient_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ---------------- Doctors ----------------

    public void addDoctor(Doctor d) throws SQLException {
        String sql = "INSERT INTO doctors (name, specialization, phone, availability) VALUES (?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getSpecialization());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getAvailability());
            ps.executeUpdate();
        }
    }

    public void updateDoctor(Doctor d) throws SQLException {
        String sql = "UPDATE doctors SET name=?, specialization=?, phone=?, availability=? WHERE doctor_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getSpecialization());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getAvailability());
            ps.setInt(5, d.getId());
            ps.executeUpdate();
        }
    }

    public void deleteDoctor(int id) throws SQLException {
        String sql = "DELETE FROM doctors WHERE doctor_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** keyword = null/blank returns all doctors; otherwise searches ID, name or specialization. */
    public List<Doctor> getDoctors(String keyword) throws SQLException {
        boolean filter = keyword != null && !keyword.isBlank();
        String sql = "SELECT * FROM doctors"
                + (filter ? " WHERE doctor_id = ? OR name LIKE ? OR specialization LIKE ?" : "")
                + " ORDER BY doctor_id";
        return queryDoctors(sql, filter ? keyword : null);
    }

    public List<Doctor> getAvailableDoctors() throws SQLException {
        return queryDoctors("SELECT * FROM doctors WHERE availability = 'Available' ORDER BY name", null);
    }

    private List<Doctor> queryDoctors(String sql, String keyword) throws SQLException {
        List<Doctor> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (keyword != null) {
                ps.setInt(1, idOrMinusOne(keyword));
                ps.setString(2, "%" + keyword.trim() + "%");
                ps.setString(3, "%" + keyword.trim() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Doctor(rs.getInt("doctor_id"), rs.getString("name"),
                            rs.getString("specialization"), rs.getString("phone"), rs.getString("availability")));
                }
            }
        }
        return list;
    }

    // ---------------- Appointments ----------------

    public boolean isSlotTaken(int doctorId, String date, String time) throws SQLException {
        String sql = "SELECT 1 FROM appointments WHERE doctor_id=? AND appointment_date=? "
                + "AND appointment_time=? AND status='Booked'";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setDate(2, Date.valueOf(LocalDate.parse(date)));
            ps.setTime(3, Time.valueOf(LocalTime.parse(time)));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void bookAppointment(Appointment a) throws SQLException {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status) "
                + "VALUES (?,?,?,?,'Booked')";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setDate(3, Date.valueOf(LocalDate.parse(a.getDate())));
            ps.setTime(4, Time.valueOf(LocalTime.parse(a.getTime())));
            ps.executeUpdate();
        }
    }

    /** patientId = null returns all appointments. */
    public List<Appointment> getAppointments(Integer patientId) throws SQLException {
        String sql = "SELECT a.*, p.name AS patient_name, d.name AS doctor_name FROM appointments a "
                + "JOIN patients p ON a.patient_id = p.patient_id "
                + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                + (patientId != null ? "WHERE a.patient_id = ? " : "")
                + "ORDER BY a.appointment_date DESC, a.appointment_time DESC";
        List<Appointment> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (patientId != null) {
                ps.setInt(1, patientId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Appointment(rs.getInt("appointment_id"), rs.getInt("patient_id"),
                            rs.getString("patient_name"), rs.getInt("doctor_id"), rs.getString("doctor_name"),
                            rs.getDate("appointment_date").toString(),
                            rs.getTime("appointment_time").toString().substring(0, 5),
                            rs.getString("status")));
                }
            }
        }
        return list;
    }

    /** Returns the number of appointments cancelled (0 if it was already cancelled). */
    public int cancelAppointment(int appointmentId) throws SQLException {
        String sql = "UPDATE appointments SET status='Cancelled' WHERE appointment_id=? AND status='Booked'";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            return ps.executeUpdate();
        }
    }

    // ---------------- Medical records ----------------

    public void addRecord(MedicalRecord r) throws SQLException {
        String sql = "INSERT INTO medical_records (patient_id, diagnosis, medicines, treatment, consultation_date) "
                + "VALUES (?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getPatientId());
            ps.setString(2, r.getDiagnosis());
            ps.setString(3, r.getMedicines());
            ps.setString(4, r.getTreatment());
            ps.setDate(5, Date.valueOf(LocalDate.parse(r.getConsultationDate())));
            ps.executeUpdate();
        }
    }

    /** patientId = null returns all records. */
    public List<MedicalRecord> getRecords(Integer patientId) throws SQLException {
        String sql = "SELECT m.*, p.name AS patient_name FROM medical_records m "
                + "JOIN patients p ON m.patient_id = p.patient_id "
                + (patientId != null ? "WHERE m.patient_id = ? " : "")
                + "ORDER BY m.consultation_date DESC, m.record_id DESC";
        List<MedicalRecord> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (patientId != null) {
                ps.setInt(1, patientId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new MedicalRecord(rs.getInt("record_id"), rs.getInt("patient_id"),
                            rs.getString("patient_name"), rs.getString("diagnosis"), rs.getString("medicines"),
                            rs.getString("treatment"), rs.getDate("consultation_date").toString()));
                }
            }
        }
        return list;
    }

    // ---------------- Bills ----------------

    public void addBill(Bill b) throws SQLException {
        String sql = "INSERT INTO bills (patient_id, consultation_charge, medicine_charge, other_charge, "
                + "total_amount, payment_status, bill_date) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, b.getPatientId());
            ps.setDouble(2, b.getConsultationCharge());
            ps.setDouble(3, b.getMedicineCharge());
            ps.setDouble(4, b.getOtherCharge());
            ps.setDouble(5, b.getTotal());
            ps.setString(6, b.getPaymentStatus());
            ps.setDate(7, Date.valueOf(b.getBillDate()));
            ps.executeUpdate();
        }
    }

    /** patientId = null returns all bills. */
    public List<Bill> getBills(Integer patientId) throws SQLException {
        String sql = "SELECT b.*, p.name AS patient_name FROM bills b "
                + "JOIN patients p ON b.patient_id = p.patient_id "
                + (patientId != null ? "WHERE b.patient_id = ? " : "")
                + "ORDER BY b.bill_id DESC";
        List<Bill> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (patientId != null) {
                ps.setInt(1, patientId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Bill(rs.getInt("bill_id"), rs.getInt("patient_id"), rs.getString("patient_name"),
                            rs.getDouble("consultation_charge"), rs.getDouble("medicine_charge"),
                            rs.getDouble("other_charge"), rs.getDouble("total_amount"),
                            rs.getString("payment_status"), rs.getDate("bill_date").toString()));
                }
            }
        }
        return list;
    }

    public void updateBillStatus(int billId, String status) throws SQLException {
        String sql = "UPDATE bills SET payment_status = ? WHERE bill_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, billId);
            ps.executeUpdate();
        }
    }

    // ---------------- Helper ----------------

    private int idOrMinusOne(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
