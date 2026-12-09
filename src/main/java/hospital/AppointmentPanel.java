package hospital;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AppointmentPanel extends BasePanel {

    private final JTextField patientIdField = UI.field(10);
    private final JComboBox<Doctor> doctorBox = new JComboBox<>();
    private final JTextField dateField = UI.field(12);
    private final JTextField timeField = UI.field(8);
    private final JTextField searchField = UI.field(10);

    public AppointmentPanel() {
        super("ID", "Patient ID", "Patient", "Doctor ID", "Doctor", "Date", "Time", "Status");

        doctorBox.setFont(UI.FONT);
        dateField.setText(LocalDate.now().toString());
        timeField.setText("10:00");

        JPanel form = UI.formPanel();
        UI.addRow(form, 0, 0, "Patient ID:", patientIdField);
        UI.addRow(form, 1, 0, "Doctor (available):", doctorBox);
        UI.addRow(form, 0, 1, "Date (yyyy-MM-dd):", dateField);
        UI.addRow(form, 1, 1, "Time (HH:mm, 24h):", timeField);

        JPanel buttons = buttonRow();
        JButton book = UI.button("Book Appointment", UI.SUCCESS);
        JButton cancel = UI.button("Cancel Selected", UI.DANGER);
        JButton search = UI.button("Search", UI.PRIMARY);
        JButton showAll = UI.button("Show All", UI.GREY);
        buttons.add(book);
        buttons.add(cancel);
        buttons.add(UI.label("   Search by Patient ID:"));
        buttons.add(searchField);
        buttons.add(search);
        buttons.add(showAll);

        book.addActionListener(e -> book());
        cancel.addActionListener(e -> cancel());
        search.addActionListener(e -> search());
        showAll.addActionListener(e -> { searchField.setText(""); load(null); });

        buildLayout("Appointment Management", form, buttons);
    }

    @Override
    public void refresh() {
        try {
            doctorBox.removeAllItems();
            for (Doctor d : service.getAvailableDoctors()) {
                doctorBox.addItem(d);
            }
        } catch (SQLException e) {
            showDbError(e);
        }
        load(null);
    }

    private void load(Integer patientId) {
        try {
            List<Appointment> list = service.getAppointments(patientId);
            model.setRowCount(0);
            for (Appointment a : list) {
                model.addRow(new Object[]{a.getId(), a.getPatientId(), a.getPatientName(), a.getDoctorId(),
                        a.getDoctorName(), a.getDate(), a.getTime(), a.getStatus()});
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private void search() {
        int id = parseInt(searchField.getText());
        if (id < 0) {
            UI.error(this, "Enter a valid numeric patient ID to search.");
            return;
        }
        load(id);
    }

    private void book() {
        int patientId = parseInt(patientIdField.getText());
        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        String date = dateField.getText().trim();
        String time = timeField.getText().trim();

        if (patientId < 0) {
            UI.error(this, "Enter a valid numeric patient ID.");
            return;
        }
        if (doctor == null) {
            UI.error(this, "No available doctor to select. Add or enable a doctor first.");
            return;
        }
        try {
            LocalDate d = LocalDate.parse(date);
            LocalTime.parse(time);
            if (d.isBefore(LocalDate.now())) {
                UI.error(this, "Appointment date cannot be in the past.");
                return;
            }
        } catch (DateTimeParseException ex) {
            UI.error(this, "Use date format yyyy-MM-dd (e.g. 2026-12-15) and time format HH:mm (e.g. 14:30).");
            return;
        }
        try {
            if (!service.patientExists(patientId)) {
                UI.error(this, "Patient ID " + patientId + " does not exist. Register the patient first.");
                return;
            }
            if (service.isSlotTaken(doctor.getId(), date, time)) {
                UI.error(this, "This doctor already has an appointment at that date and time.");
                return;
            }
            service.bookAppointment(new Appointment(patientId, doctor.getId(), date, time));
            UI.info(this, "Appointment booked successfully.");
            patientIdField.setText("");
            load(null);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private void cancel() {
        int id = selectedId();
        if (id < 0) {
            UI.error(this, "Select an appointment from the table first.");
            return;
        }
        if (!UI.confirm(this, "Cancel appointment " + id + "?")) {
            return;
        }
        try {
            if (service.cancelAppointment(id) == 0) {
                UI.error(this, "This appointment is already cancelled.");
            } else {
                UI.info(this, "Appointment cancelled.");
            }
            load(null);
        } catch (SQLException e) {
            showDbError(e);
        }
    }
}
