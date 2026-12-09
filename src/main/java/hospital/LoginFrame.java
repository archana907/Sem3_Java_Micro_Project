package hospital;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = UI.field(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final HospitalService service = new HospitalService();

    public LoginFrame() {
        setTitle("Hospital Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(450, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Hospital Management System", SwingConstants.CENTER);
        header.setFont(UI.TITLE);
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setBackground(UI.DARK);
        header.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));
        add(header, BorderLayout.NORTH);

        passwordField.setFont(UI.FONT);
        JPanel form = UI.formPanel();
        form.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        form.setLayout(new GridBagLayout());
        UI.addRow(form, 0, 0, "Username:", usernameField);
        UI.addRow(form, 0, 1, "Password:", passwordField);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Color.WHITE);
        center.add(form, BorderLayout.NORTH);

        javax.swing.JButton loginButton = UI.button("Login", UI.PRIMARY);
        loginButton.addActionListener(new ActionListener() {   // event handling with ActionListener
            @Override
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(loginButton);
        center.add(buttonPanel, BorderLayout.CENTER);

        JLabel hint = new JLabel("Default login: admin / admin123", SwingConstants.CENTER);
        hint.setFont(UI.FONT);
        hint.setForeground(UI.GREY);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        center.add(hint, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);
        getRootPane().setDefaultButton(loginButton);   // Enter key logs in
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            UI.error(this, "Please enter both username and password.");
            return;
        }
        try {
            if (service.login(username, password)) {
                new Dashboard(username).setVisible(true);
                dispose();
            } else {
                UI.error(this, "Incorrect username or password.");
                passwordField.setText("");
            }
        } catch (SQLException ex) {
            UI.error(this, "Cannot connect to the database.\n" + ex.getMessage()
                    + "\n\nCheck that MySQL is running, the SQL script was executed, and the username/password in "
                    + "DatabaseConnection.java are correct.");
        }
    }
}
