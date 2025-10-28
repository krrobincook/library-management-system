package com.library_management_system.ui;

import com.library_management_system.ui.service.ApiClient;
import com.library_management_system.ui.service.AuthService;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern; // ✅ Import Pattern for email validation

public class LoginFrame extends JFrame {

    private final JFrame previousFrame;
    private JTextField emailField;
    private JPasswordField passField;

    private static final Color BG_DARK = new Color(45, 45, 45);
    private static final Color BG_MEDIUM = new Color(60, 60, 60);
    private static final Dimension FIELD_SIZE = new Dimension(250, 35);
    private static final Dimension BUTTON_SIZE = new Dimension(250, 40);

    private final ApiClient apiClient = new ApiClient();

    public LoginFrame(JFrame previousFrame) {
        this.previousFrame = previousFrame;

        setTitle("Login");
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

        JButton backBtn = createButton("\u2190 Back");
        backBtn.setPreferredSize(new Dimension(100, 40));
        backBtn.addActionListener(e -> {
            if (previousFrame != null) previousFrame.setVisible(true);
            dispose();
        });

        header.add(backBtn);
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

        main.add(createLabel("Login", 32, true, Color.WHITE), gbc);
        main.add(Box.createVerticalStrut(20), gbc);

        main.add(createLabel("Email:", 18, false, Color.LIGHT_GRAY), gbc);
        emailField = createTextField();
        main.add(emailField, gbc);

        main.add(createLabel("Password:", 18, false, Color.LIGHT_GRAY), gbc);
        passField = createPasswordField();
        main.add(passField, gbc);

        main.add(Box.createVerticalStrut(20), gbc);

        JButton loginBtn = createButton("Login");
        loginBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passField.getPassword());

            // ✅ Add validation checks before calling the API
            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
                return; // Stop the process
            }

            if (password.length() < 8) {
                JOptionPane.showMessageDialog(this, "Password must be at least 8 characters long.", "Invalid Password", JOptionPane.WARNING_MESSAGE);
                return; // Stop the process
            }

            // If validation passes, proceed with the API call
            apiClient.login(email, password,
                    response -> {
                        try {
                            String body = response.body();
                            com.google.gson.Gson gson = new com.google.gson.Gson();
                            java.util.Map<String, Object> map = gson.fromJson(body, java.util.Map.class);

                            String token = (String) map.get("token");
                            String username = (String) map.get("username");
                            Set<String> roles = Set.copyOf((List<String>) map.get("roles"));

                            AuthService.getInstance().storeLoginData(token, username, List.copyOf(roles));

                            SwingUtilities.invokeLater(() -> {
                                new DashboardFrame(token, List.copyOf(roles), username).setVisible(true);
                                dispose();
                            });
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(this, "Failed to parse login response.");
                        }
                    },
                    ex -> SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(this, "Login failed: " + ex.getMessage(), "Login Error", JOptionPane.ERROR_MESSAGE))
            );
        });

        JButton registerBtn = createButton("Register");
        registerBtn.addActionListener(e -> {
            new RegisterFrame(this).setVisible(true);
            dispose();
        });

        main.add(loginBtn, gbc);
        main.add(Box.createVerticalStrut(10), gbc);
        main.add(registerBtn, gbc);

        return main;
    }

    // ✅ Add a helper method for email validation
    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        // A simple regex to check for a valid email pattern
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
        btn.setPreferredSize(BUTTON_SIZE);
        btn.setBackground(BG_MEDIUM);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame(null);
            login.setVisible(true);
        });
    }
}