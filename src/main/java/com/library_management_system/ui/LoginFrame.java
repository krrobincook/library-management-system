package com.library_management_system.ui;

import javax.swing.*;
import java.awt.*;
import javax.swing.text.JTextComponent;
import com.library_management_system.ui.DashboardFrame;

public class LoginFrame extends JFrame {

    private final JFrame previousFrame;
    private JTextField userField;
    private JPasswordField passField;

    private static final Color BG_DARK = new Color(45, 45, 45);
    private static final Color BG_MEDIUM = new Color(60, 60, 60);
    private static final Dimension FIELD_SIZE = new Dimension(250, 35);
    private static final Dimension BUTTON_SIZE = new Dimension(250, 40);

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

        main.add(createLabel("Username:", 18, false, Color.LIGHT_GRAY), gbc);
        userField = createTextField();
        main.add(userField, gbc);

        main.add(createLabel("Password:", 18, false, Color.LIGHT_GRAY), gbc);
        passField = createPasswordField();
        main.add(passField, gbc);

        main.add(Box.createVerticalStrut(20), gbc);

        JButton loginBtn = createButton("Login");
        loginBtn.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());

            // TODO: Replace this with actual backend login API call
            // Example response:
            // { "token": "abc123", "username": "admin", "roles": ["ADMIN"] }

            // TEMP: simulate roles for testing
            java.util.List<String> roles;
            if (username.equalsIgnoreCase("admin")) {
                roles = java.util.List.of("ADMIN");
            } else {
                roles = java.util.List.of("USER");
            }

            DashboardFrame dashboard = new DashboardFrame("dummyToken", roles, "Pranay");
            dashboard.setVisible(true);
            dispose();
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
