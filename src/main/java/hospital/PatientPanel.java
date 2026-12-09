package hospital;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.sql.SQLException;
import java.util.List;

public class PatientPanel extends BasePanel {

    private final JTextField idField = UI.field(8);
    private final JTextField nameField = UI.field(20);
    private final JTextField ageField = UI.field(8);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField phoneField = UI.field(15);
    private final JTextField addressField = UI.field(25);
    private final JTextArea historyArea = new JTextArea(2, 25);
    private final JTextField searchField = UI.field(15);

    public PatientPanel() {
        super("ID", "Name", "Age", "Gender", "Phone", "Address", "Medical History");

        idField.setEditable(false);
        idField.setToolTipText("Generated automatically");
        genderBox.setFont(UI.FONT);
        historyArea.setFont(UI.FONT);
        historyArea.setLineWrap(true);

        JPanel form = UI.formPanel();
        UI.addRow(form, 0, 0, "Patient ID:", idField);
        UI.addRow(form, 1, 0, "Name:", nameField);
        UI.addRow(form, 0, 1, "Age:", ageField);
        UI.addRow(form, 1, 1, "Gender:", genderBox);
        UI.addRow(form, 0, 2, "Phone (10 digits):", phoneField);
        UI.addRow(form, 1, 2, "Address:", addressField);
        UI.addRow(form, 0, 3, "Medical History:", new JScrollPane(historyArea));

        JPanel buttons = buttonRow();
        JButton add = UI.button("Register", UI.SUCCESS);
        JButton update = UI.button("Update", UI.PRIMARY);
        JButton delete = UI.button("Delete", UI.DANGER);
        JButton clear = UI.button("Clear", UI.GREY);
        JButton search = UI.button("Search", UI.PRIMARY);
        JButton showAll = UI.button("Show All", UI.GREY);
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);
        buttons.add(UI.label("   Search ID/Name:"));
        buttons.add(searchField);
        buttons.add(search);
        buttons.add(showAll);

        add.addActionListener(e -> addPatient());
        update.addActionListener(e -> updatePatient());
        delete.addActionListener(e -> deletePatient());
        clear.addActionListener(e -> clearForm());
        search.addActionListener(e -> load(searchField.getText()));
        showAll.addActionListener(e -> { searchField.setText(""); load(null); });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromRow();
            }
        });

        buildLayout("Patient Management", form, buttons);
    }

    @Override
    public void refresh() {
        load(null);
    }

    private void load(String keyword) {
        try {
            List<Patient> patients = service.getPatients(keyword);
            model.setRowCount(0);
            for (Patient p : patients) {
                model.addRow(new Object[]{p.getId(), p.getName(), p.getAge(), p.getGender(), p.getPhone(),
                        p.getAddress(), p.getMedicalHistory()});
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    /** Validates the form; returns null (after showing a message) if something is wrong. */
    private Patient readForm() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        if (name.isEmpty() || phone.isEmpty() || address.isEmpty() || ageField.getText().trim().isEmpty()) {
            UI.error(this, "Name, age, phone and address are required.");
            return null;
        }
        int age = parseInt(ageField.getText());
        if (age < 0 || age > 120) {
            UI.error(this, "Age must be a whole number between 0 and 120.");
            return null;
        }
        if (!phone.matches("\\d{10}")) {
            UI.error(this, "Phone number must contain exactly 10 digits.");
            return null;
        }
        return new Patient(name, age, (String) genderBox.getSelectedItem(), phone, address,
                historyArea.getText().trim());
    }

    private void addPatient() {
        Patient p = readForm();
        if (p == null) {
            return;
        }
        try {
            service.addPatient(p);
            UI.info(this, "Patient registered successfully.");
            clearForm();
            load(null);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private void updatePatient() {
        int id = parseInt(idField.getText());
        if (id < 0) {
            UI.error(this, "Select a patient from the table first.");
            return;
        }
        Patient p = readForm();
        if (p == null) {
            return;
        }
        p.setId(id);
        try {
            service.updatePatient(p);
            UI.info(this, "Patient details updated.");
            load(null);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private void deletePatient() {
        int id = parseInt(idField.getText());
        if (id < 0) {
            UI.error(this, "Select a patient from the table first.");
            return;
        }
        if (!UI.confirm(this, "Delete patient " + id + "? Their appointments, records and bills will also be deleted.")) {
            return;
        }
        try {
            service.deletePatient(id);
            UI.info(this, "Patient deleted.");
            clearForm();
            load(null);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private void fillFormFromRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText(String.valueOf(model.getValueAt(row, 0)));
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        ageField.setText(String.valueOf(model.getValueAt(row, 2)));
        genderBox.setSelectedItem(model.getValueAt(row, 3));
        phoneField.setText(String.valueOf(model.getValueAt(row, 4)));
        addressField.setText(String.valueOf(model.getValueAt(row, 5)));
        Object history = model.getValueAt(row, 6);
        historyArea.setText(history == null ? "" : history.toString());
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        genderBox.setSelectedIndex(0);
        phoneField.setText("");
        addressField.setText("");
        historyArea.setText("");
        table.clearSelection();
    }
}
