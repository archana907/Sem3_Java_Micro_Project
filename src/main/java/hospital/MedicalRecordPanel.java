package hospital;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class MedicalRecordPanel extends BasePanel {

    private final JTextField patientIdField = UI.field(10);
    private final JTextField dateField = UI.field(12);
    private final JTextField diagnosisField = UI.field(25);
    private final JTextField medicinesField = UI.field(25);
    private final JTextField treatmentField = UI.field(25);
    private final JTextField searchField = UI.field(10);

    public MedicalRecordPanel() {
        super("Record ID", "Patient ID", "Patient", "Diagnosis", "Medicines", "Treatment", "Consultation Date");

        dateField.setText(LocalDate.now().toString());

        JPanel form = UI.formPanel();
        UI.addRow(form, 0, 0, "Patient ID:", patientIdField);
        UI.addRow(form, 1, 0, "Consultation Date:", dateField);
        UI.addRow(form, 0, 1, "Diagnosis:", diagnosisField);
        UI.addRow(form, 1, 1, "Medicines:", medicinesField);
        UI.addRow(form, 0, 2, "Treatment:", treatmentField);

        JPanel buttons = buttonRow();
        JButton add = UI.button("Add Record", UI.SUCCESS);
        JButton clear = UI.button("Clear", UI.GREY);
        JButton search = UI.button("Search", UI.PRIMARY);
        JButton showAll = UI.button("Show All", UI.GREY);
        buttons.add(add);
        buttons.add(clear);
        buttons.add(UI.label("   Medical history of Patient ID:"));
        buttons.add(searchField);
        buttons.add(search);
        buttons.add(showAll);

        add.addActionListener(e -> addRecord());
        clear.addActionListener(e -> clearForm());
        search.addActionListener(e -> search());
        showAll.addActionListener(e -> { searchField.setText(""); load(null); });

        buildLayout("Medical Records", form, buttons);
    }

    @Override
    public void refresh() {
        load(null);
    }

    private void load(Integer patientId) {
        try {
            List<MedicalRecord> list = service.getRecords(patientId);
            model.setRowCount(0);
            for (MedicalRecord r : list) {
                model.addRow(new Object[]{r.getId(), r.getPatientId(), r.getPatientName(), r.getDiagnosis(),
                        r.getMedicines(), r.getTreatment(), r.getConsultationDate()});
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

    private void addRecord() {
        int patientId = parseInt(patientIdField.getText());
        String diagnosis = diagnosisField.getText().trim();
        String date = dateField.getText().trim();
        if (patientId < 0) {
            UI.error(this, "Enter a valid numeric patient ID.");
            return;
        }
        if (diagnosis.isEmpty()) {
            UI.error(this, "Diagnosis is required.");
            return;
        }
        try {
            LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            UI.error(this, "Use date format yyyy-MM-dd (e.g. 2026-12-15).");
            return;
        }
        try {
            if (!service.patientExists(patientId)) {
                UI.error(this, "Patient ID " + patientId + " does not exist.");
                return;
            }
            service.addRecord(new MedicalRecord(patientId, diagnosis, medicinesField.getText().trim(),
                    treatmentField.getText().trim(), date));
            UI.info(this, "Medical record added.");
            clearForm();
            load(null);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private void clearForm() {
        patientIdField.setText("");
        diagnosisField.setText("");
        medicinesField.setText("");
        treatmentField.setText("");
        dateField.setText(LocalDate.now().toString());
    }
}
