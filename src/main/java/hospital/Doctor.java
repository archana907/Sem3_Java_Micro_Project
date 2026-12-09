package hospital;

public class Doctor extends Person {
    private String specialization;
    private String availability;

    public Doctor(int id, String name, String specialization, String phone, String availability) {
        super(id, name, phone);
        this.specialization = specialization;
        this.availability = availability;
    }

    public Doctor(String name, String specialization, String phone, String availability) {
        this(0, name, specialization, phone, availability);
    }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    @Override
    public String getRole() { return "Doctor"; }

    @Override
    public String getSummary() {
        return super.getSummary() + " - " + specialization;
    }

    /** Used by the doctor combo box in the appointment screen. */
    @Override
    public String toString() {
        return getId() + " - " + getName() + " (" + specialization + ")";
    }
}
