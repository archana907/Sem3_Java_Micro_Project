package hospital;

public class Bill implements Displayable {
    private int id;
    private int patientId;
    private String patientName;
    private double consultationCharge;
    private double medicineCharge;
    private double otherCharge;
    private double total;
    private String paymentStatus; // Paid / Unpaid
    private String billDate;

    /** New bill: the total is calculated automatically. */
    public Bill(int patientId, double consultationCharge, double medicineCharge, double otherCharge,
                String paymentStatus, String billDate) {
        this.patientId = patientId;
        this.consultationCharge = consultationCharge;
        this.medicineCharge = medicineCharge;
        this.otherCharge = otherCharge;
        this.total = consultationCharge + medicineCharge + otherCharge;
        this.paymentStatus = paymentStatus;
        this.billDate = billDate;
    }

    /** Bill loaded from the database. */
    public Bill(int id, int patientId, String patientName, double consultationCharge, double medicineCharge,
                double otherCharge, double total, String paymentStatus, String billDate) {
        this(patientId, consultationCharge, medicineCharge, otherCharge, paymentStatus, billDate);
        this.id = id;
        this.patientName = patientName;
        this.total = total;
    }

    public int getId() { return id; }
    public int getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public double getConsultationCharge() { return consultationCharge; }
    public double getMedicineCharge() { return medicineCharge; }
    public double getOtherCharge() { return otherCharge; }
    public double getTotal() { return total; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getBillDate() { return billDate; }

    @Override
    public String getSummary() {
        return "Bill #" + id + ": " + total + " [" + paymentStatus + "]";
    }
}
