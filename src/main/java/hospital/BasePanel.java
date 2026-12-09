package hospital;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;

/** Parent of all module screens: title + form on top, JTable below (inheritance). */
public abstract class BasePanel extends JPanel implements Refreshable {

    protected final HospitalService service = new HospitalService();
    protected final DefaultTableModel model;
    protected final JTable table;

    protected BasePanel(String... columns) {
        model = UI.model(columns);
        table = UI.table(model);
        setLayout(new BorderLayout(10, 10));
        setBackground(UI.BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    }

    /** Call once from the subclass constructor after the form is built. */
    protected void buildLayout(String title, JComponent form, JComponent buttons) {
        JLabel heading = new JLabel(title);
        heading.setFont(UI.TITLE);
        heading.setForeground(UI.DARK);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(heading, BorderLayout.NORTH);
        north.add(form, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    protected JPanel buttonRow() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setOpaque(false);
        return p;
    }

    protected void showDbError(SQLException e) {
        UI.error(this, "Database error: " + e.getMessage()
                + "\n\nCheck that MySQL is running and the username/password in DatabaseConnection.java are correct.");
    }

    /** Selected row's first column (the ID), or -1 if no row is selected. */
    protected int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : Integer.parseInt(model.getValueAt(row, 0).toString());
    }

    /** Parses a whole number; returns -1 if the text is not a valid number. */
    protected int parseInt(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
