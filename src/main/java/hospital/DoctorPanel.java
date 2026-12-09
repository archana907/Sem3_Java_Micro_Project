package hospital;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.sql.SQLException;
import java.util.List;

public class DoctorPanel extends BasePanel {

    private final JTextField idField = UI.field(8);
    private final JTextField nameField = UI.field(20);
    private final JTextField specField = UI.field(20);
    private final JTextField phoneField = UI.field(15);
    private final JComboBox<String> availabilityBox = new JComboBox<>(new String[]{"Available", "Unavailable"});
    private final JTextField searchField = UI.field(15);

    public DoctorPanel() {
        super("ID", "Name", "Specialization", "Phone", "Availability");

        idField.setEditable(false);
        availabilityBox.setFont(UI.FONT);

        JPanel form = UI.formPanel();
        UI.addRow(form, 0, 0, "Doctor ID:", idField);
        UI.addRow(form, 1, 0, "Name:", nameField);
        UI.addRow(form, 0, 1, "Specialization:", specField);
        UI.addRow(form, 1, 1, "Phone (10 digits):", phoneField);
        UI.addRow(form, 0, 2, "Availability:", availabilityBox);

        JPanel buttons = buttonRow();
        JButton add = UI.button("Add Doctor", UI.SUCCESS);
        JButton update = UI.button("Update", UI.PRIMARY);
        JButton delete = UI.button("Delete", UI.DANGER);
        JButton clear = UI.button("Clear", UI.GREY);
        JButton search = UI.button("Search", UI.PRIMARY);
        JButton showAll = UI.button("Show All", UI.GREY);
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);
        buttons.add(UI.label("   Search:"));
        buttons.add(searchField);
        buttons.add(search);
        buttons.add(showAll);

        add.addActionListener(e -> addDoctor());
        update.addActionListener(e -> updateDoctor());
        delete.addActionListener(e -> deleteDoctor());
        clear.addActionListener(e -> clearForm());
        search.addActionListener(e -> load(searchField.getText()));
        showAll.addActionListener(e -> { searchField.setText(""); load(null); });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromRow();
            }
        });

        buildLayout("Doctor Management", form, buttons);
    }

    @Override
    public void refresh() {
        load(null);
    }

    private void load(String keyword) {
        try {
            List<Doctor> doctors = service.getDoctors(keyword);
            model.setRowCount(0);
            for (Doctor d : doctors) {
                model.addRow(new Object[]{d.getId(), d.getName(), d.getSpecialization(), d.getPhone(),
                        d.getAvailability()});
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private Doctor readForm() {
        String name = nameField.getText().trim();
        String spec = specField.getText().trim();
        String phone = phoneField.getText().trim();
        if (name.isEmpty() || spec.isEmpty() || phone.isEmpty()) {
            UI.error(this, "Name, specialization and phone are required.");
            return null;
        }
        if (!phone.matches("\\d{10}")) {
            UI.error(this, "Phone number must contain exactly 10 digits.");
            return null;
        }
        return new Doctor(name, spec, phone, (String) availabilityBox.getSelectedItem());
    }

    private void addDoctor() {
        Doctor d = readForm();
        if (d == null) {
            return;
        }
        try {
            service.addDoctor(d);
            UI.info(this, "Doctor added successfully.");
            clearForm();
            load(null);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private void updateDoctor() {
        int id = parseInt(idField.getText());
        if (id < 0) {
            UI.error(this, "Select a doctor from the table first.");
            return;
        }
        Doctor d = readForm();
        if (d == null) {
            return;
        }
        d.setId(id);
        try {
            service.updateDoctor(d);
            UI.info(this, "Doctor details updated.");
            load(null);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private void deleteDoctor() {
        int id = parseInt(idField.getText());
        if (id < 0) {
            UI.error(this, "Select a doctor from the table first.");
            return;
        }
        if (!UI.confirm(this, "Delete doctor " + id + "? Their appointments will also be deleted.")) {
            return;
        }
        try {
            service.deleteDoctor(id);
            UI.info(this, "Doctor deleted.");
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
        specField.setText(String.valueOf(model.getValueAt(row, 2)));
        phoneField.setText(String.valueOf(model.getValueAt(row, 3)));
        availabilityBox.setSelectedItem(model.getValueAt(row, 4));
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        specField.setText("");
        phoneField.setText("");
        availabilityBox.setSelectedIndex(0);
        table.clearSelection();
    }
}
