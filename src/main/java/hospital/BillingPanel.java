package hospital;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BillingPanel extends BasePanel {

    private final JTextField patientIdField = UI.field(10);
    private final JTextField consultationField = UI.field(10);
    private final JTextField medicineField = UI.field(10);
    private final JTextField otherField = UI.field(10);
    private final JLabel totalLabel = UI.label("0.00");
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Unpaid", "Paid"});
    private final JTextField searchField = UI.field(10);

    public BillingPanel() {
        super("Bill ID", "Patient ID", "Patient", "Consultation", "Medicine", "Other", "Total", "Status", "Date");

        statusBox.setFont(UI.FONT);
        consultationField.setText("0");
        medicineField.setText("0");
        otherField.setText("0");

        JPanel form = UI.formPanel();
        UI.addRow(form, 0, 0, "Patient ID:", patientIdField);
        UI.addRow(form, 1, 0, "Payment Status:", statusBox);
        UI.addRow(form, 0, 1, "Consultation Charge:", consultationField);
        UI.addRow(form, 1, 1, "Medicine Charge:", medicineField);
        UI.addRow(form, 0, 2, "Other Charges:", otherField);
        UI.addRow(form, 1, 2, "TOTAL AMOUNT:", totalLabel);

        // The total updates automatically while typing
        DocumentListener totalUpdater = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateTotal(); }
            @Override public void removeUpdate(DocumentEvent e) { updateTotal(); }
            @Override public void changedUpdate(DocumentEvent e) { updateTotal(); }
        };
        consultationField.getDocument().addDocumentListener(totalUpdater);
        medicineField.getDocument().addDocumentListener(totalUpdater);
        otherField.getDocument().addDocumentListener(totalUpdater);

        JPanel buttons = buttonRow();
        JButton generate = UI.button("Generate Bill", UI.SUCCESS);
        JButton setStatus = UI.button("Set Selected Bill Status", UI.PRIMARY);
        JButton search = UI.button("Search", UI.PRIMARY);
        JButton showAll = UI.button("Show All", UI.GREY);
        buttons.add(generate);
        buttons.add(setStatus);
        buttons.add(UI.label("   Bills of Patient ID:"));
        buttons.add(searchField);
        buttons.add(search);
        buttons.add(showAll);

        generate.addActionListener(e -> generateBill());
        setStatus.addActionListener(e -> changeStatus());
        search.addActionListener(e -> search());
        showAll.addActionListener(e -> { searchField.setText(""); load(null); });

        buildLayout("Billing", form, buttons);
    }

    @Override
    public void refresh() {
        load(null);
    }

    private void load(Integer patientId) {
        try {
            List<Bill> list = service.getBills(patientId);
            model.setRowCount(0);
            for (Bill b : list) {
                model.addRow(new Object[]{b.getId(), b.getPatientId(), b.getPatientName(),
                        String.format("%.2f", b.getConsultationCharge()), String.format("%.2f", b.getMedicineCharge()),
                        String.format("%.2f", b.getOtherCharge()), String.format("%.2f", b.getTotal()),
                        b.getPaymentStatus(), b.getBillDate()});
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private void updateTotal() {
        try {
            double total = amount(consultationField) + amount(medicineField) + amount(otherField);
            totalLabel.setText(String.format("%.2f", total));
        } catch (NumberFormatException e) {
            totalLabel.setText("Invalid");
        }
    }

    /** Blank counts as 0; negative or non-numeric input throws NumberFormatException. */
    private double amount(JTextField field) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            return 0;
        }
        double value = Double.parseDouble(text);
        if (value < 0) {
            throw new NumberFormatException("negative");
        }
        return value;
    }

    private void search() {
        int id = parseInt(searchField.getText());
        if (id < 0) {
            UI.error(this, "Enter a valid numeric patient ID to search.");
            return;
        }
        load(id);
    }

    private void generateBill() {
        int patientId = parseInt(patientIdField.getText());
        if (patientId < 0) {
            UI.error(this, "Enter a valid numeric patient ID.");
            return;
        }
        double consultation;
        double medicine;
        double other;
        try {
            consultation = amount(consultationField);
            medicine = amount(medicineField);
            other = amount(otherField);
        } catch (NumberFormatException e) {
            UI.error(this, "Charges must be non-negative numbers.");
            return;
        }
        try {
            if (!service.patientExists(patientId)) {
                UI.error(this, "Patient ID " + patientId + " does not exist.");
                return;
            }
            Bill bill = new Bill(patientId, consultation, medicine, other,
                    (String) statusBox.getSelectedItem(), LocalDate.now().toString());
            service.addBill(bill);
            UI.info(this, "Bill generated. Total amount: " + String.format("%.2f", bill.getTotal()));
            patientIdField.setText("");
            consultationField.setText("0");
            medicineField.setText("0");
            otherField.setText("0");
            load(null);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private void changeStatus() {
        int id = selectedId();
        if (id < 0) {
            UI.error(this, "Select a bill from the table first.");
            return;
        }
        String status = (String) statusBox.getSelectedItem();
        try {
            service.updateBillStatus(id, status);
            UI.info(this, "Bill " + id + " marked as " + status + ".");
            load(null);
        } catch (SQLException e) {
            showDbError(e);
        }
    }
}
