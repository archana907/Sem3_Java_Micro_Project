package hospital;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Main window: sidebar navigation + CardLayout with one panel per module. */
public class Dashboard extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final HospitalService service = new HospitalService();
    private final Map<String, Refreshable> screens = new LinkedHashMap<>();

    private final JLabel patientsCount = new JLabel("0", SwingConstants.CENTER);
    private final JLabel doctorsCount = new JLabel("0", SwingConstants.CENTER);
    private final JLabel appointmentsCount = new JLabel("0", SwingConstants.CENTER);
    private final JLabel billsCount = new JLabel("0", SwingConstants.CENTER);

    public Dashboard(String username) {
        setTitle("Hospital Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 700);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Register the screens (ArrayList/Map + polymorphism through Refreshable)
        screens.put("Dashboard", this::refreshStats);
        screens.put("Patients", new PatientPanel());
        screens.put("Doctors", new DoctorPanel());
        screens.put("Appointments", new AppointmentPanel());
        screens.put("Medical Records", new MedicalRecordPanel());
        screens.put("Billing", new BillingPanel());

        content.add(buildHome(username), "Dashboard");
        for (Map.Entry<String, Refreshable> entry : screens.entrySet()) {
            if (entry.getValue() instanceof JPanel) {
                content.add((JPanel) entry.getValue(), entry.getKey());
            }
        }

        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        show("Dashboard");
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(UI.DARK);
        side.setPreferredSize(new Dimension(210, 0));
        side.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));

        JLabel logo = new JLabel("HMS");
        logo.setFont(UI.TITLE);
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        side.add(logo);
        side.add(Box.createVerticalStrut(25));

        for (String name : screens.keySet()) {
            JButton b = UI.button(name, UI.DARK);
            b.setAlignmentX(LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.addActionListener(e -> show(name));
            side.add(b);
            side.add(Box.createVerticalStrut(6));
        }

        side.add(Box.createVerticalGlue());
        JButton logout = UI.button("Logout", UI.DANGER);
        logout.setAlignmentX(LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logout.addActionListener(e -> logout());
        side.add(logout);
        return side;
    }

    private JPanel buildHome(String username) {
        JPanel home = new JPanel(new BorderLayout(0, 25));
        home.setBackground(UI.BG);
        home.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel welcome = new JLabel("Welcome, " + username + "!");
        welcome.setFont(UI.TITLE);
        welcome.setForeground(UI.DARK);
        home.add(welcome, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(2, 2, 20, 20));
        stats.setOpaque(false);
        stats.add(statCard("Total Patients", patientsCount, new Color(0, 102, 153)));
        stats.add(statCard("Total Doctors", doctorsCount, new Color(39, 174, 96)));
        stats.add(statCard("Total Appointments", appointmentsCount, new Color(230, 126, 34)));
        stats.add(statCard("Total Bills", billsCount, new Color(142, 68, 173)));
        home.add(stats, BorderLayout.CENTER);
        return home;
    }

    private JPanel statCard(String title, JLabel value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        t.setForeground(Color.WHITE);
        value.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 56));
        value.setForeground(Color.WHITE);
        card.add(t, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private void show(String name) {
        screens.get(name).refresh();
        cards.show(content, name);
    }

    private void refreshStats() {
        try {
            patientsCount.setText(String.valueOf(service.count("patients")));
            doctorsCount.setText(String.valueOf(service.count("doctors")));
            appointmentsCount.setText(String.valueOf(service.count("appointments")));
            billsCount.setText(String.valueOf(service.count("bills")));
        } catch (SQLException e) {
            UI.error(this, "Database error: " + e.getMessage());
        }
    }

    private void logout() {
        if (UI.confirm(this, "Are you sure you want to log out?")) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
