package hospital;

public class Appointment implements Displayable {
    private int id;
    private int patientId;
    private int doctorId;
    private String patientName;
    private String doctorName;
    private String date;   // yyyy-MM-dd
    private String time;   // HH:mm
    private String status; // Booked / Cancelled

    /** Constructor for a new appointment. */
    public Appointment(int patientId, int doctorId, String date, String time) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
        this.status = "Booked";
    }

    /** Constructor for an appointment loaded from the database. */
    public Appointment(int id, int patientId, String patientName, int doctorId, String doctorName,
                       String date, String time, String status) {
        this(patientId, doctorId, date, time);
        this.id = id;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.status = status;
    }

    public int getId() { return id; }
    public int getPatientId() { return patientId; }
    public int getDoctorId() { return doctorId; }
    public String getPatientName() { return patientName; }
    public String getDoctorName() { return doctorName; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getStatus() { return status; }

    @Override
    public String getSummary() {
        return "Appointment #" + id + " on " + date + " " + time + " [" + status + "]";
    }
}
