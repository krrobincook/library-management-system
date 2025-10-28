package com.library_management_system.ui;

import com.library_management_system.ui.service.ApiClient;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.regex.Pattern; // ✅ Import Pattern for email validation

public class RegisterFrame extends JFrame {

    private final JFrame previousFrame;
    private JTextField userField, emailField;
    private JPasswordField passField;

    private static final Color BG_DARK = new Color(45, 45, 45);
    private static final Color BG_MEDIUM = new Color(60, 60, 60);
    private static final Dimension FIELD_SIZE = new Dimension(250, 35);
    private final ApiClient apiClient = new ApiClient();

    public RegisterFrame(JFrame previousFrame) {
        this.previousFrame = previousFrame;

        setTitle("Register");
        setExtendedState(MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        JPanel main = createMainPanel();
        JScrollPane scroll = new JScrollPane(main);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(BG_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));
        JButton backBtn = new JButton("\u2190 Back to Login");
        backBtn.setPreferredSize(new Dimension(150, 40));
        backBtn.setBackground(BG_MEDIUM);
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        header.add(backBtn);
        backBtn.addActionListener(e -> {
            previousFrame.setVisible(true);
            dispose();
        });
        return header;
    }

    private JPanel createMainPanel() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(BG_DARK);
        main.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        main.add(createLabel("Create Account", 32, true, Color.WHITE), gbc);
        main.add(Box.createVerticalStrut(20), gbc);

        main.add(createLabel("Username:", 18, false, Color.LIGHT_GRAY), gbc);
        userField = createTextField();
        main.add(userField, gbc);

        main.add(createLabel("Email:", 18, false, Color.LIGHT_GRAY), gbc);
        emailField = createTextField();
        main.add(emailField, gbc);

        main.add(createLabel("Password:", 18, false, Color.LIGHT_GRAY), gbc);
        passField = createPasswordField();
        main.add(passField, gbc);

        main.add(Box.createVerticalStrut(20), gbc);

        JButton registerBtn = createButton("Register");
        main.add(registerBtn, gbc);

        registerBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passField.getPassword());

            // ✅ Add validation checks before calling the API
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username cannot be empty.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (password.length() < 8) {
                JOptionPane.showMessageDialog(this, "Password must be at least 8 characters long.", "Invalid Password", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // If validation passes, call the API
            apiClient.registerUser(username, email, password,
                    response -> SwingUtilities.invokeLater(() -> {
                        if (response.statusCode() == 200 || response.statusCode() == 201) {
                            JOptionPane.showMessageDialog(this, "Registration successful! Please login.");
                            new LoginFrame(null).setVisible(true);
                            dispose();
                        } else {
                            JOptionPane.showMessageDialog(this, "Registration failed: " + response.body(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }),
                    ex -> SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE))
            );
        });

        return main;
    }

    // ✅ Add the email validation helper method
    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) return false;
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";
        return Pattern.compile(emailRegex).matcher(email).matches();
    }

    private JLabel createLabel(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        styleInput(field);
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        styleInput(field);
        return field;
    }

    private void styleInput(JTextComponent field) {
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setBackground(BG_MEDIUM);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setPreferredSize(FIELD_SIZE);
        field.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true));
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(250, 40));
        btn.setBackground(BG_MEDIUM);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }
}