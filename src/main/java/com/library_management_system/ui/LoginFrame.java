package com.library_management_system.ui;

import com.library_management_system.ui.service.ApiClient;
import com.library_management_system.ui.service.AuthService;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.List;
import java.util.Set;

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
            String email = emailField.getText();
            String password = new String(passField.getPassword());

            apiClient.login(email, password,
                    response -> {
                        try {
                            String body = response.body();
                            // Parse JSON manually using Gson
                            com.google.gson.Gson gson = new com.google.gson.Gson();
                            java.util.Map<String, Object> map = gson.fromJson(body, java.util.Map.class);

                            String token = (String) map.get("token");
                            String username = (String) map.get("username");
                            Set<String> roles = Set.copyOf((List<String>) map.get("roles"));

                            // Store login info
                            AuthService.getInstance().storeLoginData(token, username, List.copyOf(roles));

                            SwingUtilities.invokeLater(() -> {
                                DashboardFrame dashboard = new DashboardFrame(token, List.copyOf(roles), username);
                                dashboard.setVisible(true);
                                dispose();
                            });
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(this, "Failed to parse login response.");
                        }
                    },
                    ex -> SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(this, "Login failed: " + ex.getMessage()))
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
