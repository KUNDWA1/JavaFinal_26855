package view;

import rmi.RMIClient;
import model.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JTabbedPane tabbedPane;

    public LoginFrame() {
        setTitle("EventConnect - Login / Register");
        setSize(480, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(30, 60, 120));
        header.setPreferredSize(new Dimension(480, 70));
        JLabel title = new JLabel("EventConnect Platform");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Login", buildLoginPanel());
        tabbedPane.addTab("Register", buildRegisterPanel());

        add(header, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        JTextField loginEmail = new JTextField(20);
        JPasswordField loginPassword = new JPasswordField(20);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        panel.add(loginEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(loginPassword, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(30, 60, 120));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setPreferredSize(new Dimension(200, 38));

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(loginBtn, gbc);

        loginBtn.addActionListener(e -> {
            String email = loginEmail.getText().trim();
            String password = new String(loginPassword.getPassword()).trim();

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email and password are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                User user = RMIClient.getService().login(email, password);
                JOptionPane.showMessageDialog(this, "Welcome back, " + user.getName() + "!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                openOTPVerification(user);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);

        nameField = new JTextField(20);
        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);
        roleCombo = new JComboBox<>(new String[]{"PLANNER", "VENDOR"});

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; panel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; panel.add(roleCombo, gbc);

        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(0, 128, 96));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerBtn.setPreferredSize(new Dimension(200, 38));

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(registerBtn, gbc);

        registerBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String role = (String) roleCombo.getSelectedItem();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                User user = RMIClient.getService().register(name, email, password, role);
                JOptionPane.showMessageDialog(this, "Account created successfully! Welcome, " + user.getName(), "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
                tabbedPane.setSelectedIndex(0);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private void openOTPVerification(User user) {
        try {
            String otp = RMIClient.getService().generateOTP(user.getEmail());
            String input = JOptionPane.showInputDialog(this,
                    "An OTP has been sent to: " + user.getEmail() + "\nEnter OTP to continue:",
                    "OTP Verification", JOptionPane.QUESTION_MESSAGE);

            if (input == null || input.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "OTP verification cancelled.", "Cancelled", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean verified = RMIClient.getService().verifyOTP(user.getEmail(), input.trim());
            if (verified) {
                JOptionPane.showMessageDialog(this, "OTP verified successfully!", "Verified", JOptionPane.INFORMATION_MESSAGE);
                openDashboard(user);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid OTP. Please try again.", "OTP Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openDashboard(User user) {
        dispose();
        if (user.getRole() == User.Role.PLANNER) {
            new PlannerDashboard(user).setVisible(true);
        } else {
            new VendorDashboard(user).setVisible(true);
        }
    }
}
