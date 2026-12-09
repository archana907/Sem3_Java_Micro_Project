package hospital;

public class MedicalRecord implements Displayable {
    private int id;
    private int patientId;
    private String patientName;
    private String diagnosis;
    private String medicines;
    private String treatment;
    private String consultationDate;

    public MedicalRecord(int patientId, String diagnosis, String medicines, String treatment, String consultationDate) {
        this.patientId = patientId;
        this.diagnosis = diagnosis;
        this.medicines = medicines;
        this.treatment = treatment;
        this.consultationDate = consultationDate;
    }

    public MedicalRecord(int id, int patientId, String patientName, String diagnosis, String medicines,
                         String treatment, String consultationDate) {
        this(patientId, diagnosis, medicines, treatment, consultationDate);
        this.id = id;
        this.patientName = patientName;
    }

    public int getId() { return id; }
    public int getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public String getDiagnosis() { return diagnosis; }
    public String getMedicines() { return medicines; }
    public String getTreatment() { return treatment; }
    public String getConsultationDate() { return consultationDate; }

    @Override
    public String getSummary() {
        return "Record #" + id + ": " + diagnosis + " (" + consultationDate + ")";
    }
}
