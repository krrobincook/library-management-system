package com.library_management_system.ui;

import com.library_management_system.ui.service.ApiClient;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private JFrame previousFrame;
    private JTextField userField, emailField;
    private JPasswordField passField;

    public RegisterFrame(JFrame previousFrame) {
        this.previousFrame = previousFrame;

        setTitle("Register");
        setExtendedState(MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header with back button
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(new Color(45, 45, 45));
        header.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));
        JButton backBtn = new JButton("\u2190 Back to Login");
        backBtn.setPreferredSize(new Dimension(150, 40));
        backBtn.setBackground(new Color(60, 60, 60));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        header.add(backBtn);
        add(header, BorderLayout.NORTH);

        // Main scrollable panel
        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(new Color(45, 45, 45));
        main.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);

        main.add(createLabel("Create Account", 32, true, Color.WHITE), gbc);
        main.add(Box.createVerticalStrut(20), gbc);

        main.add(createLabel("Username:", 18, false, Color.LIGHT_GRAY), gbc);
        userField = createField();
        main.add(userField, gbc);

        main.add(createLabel("Email:", 18, false, Color.LIGHT_GRAY), gbc);
        emailField = createField();
        main.add(emailField, gbc);

        main.add(createLabel("Password:", 18, false, Color.LIGHT_GRAY), gbc);
        passField = createPasswordField();
        main.add(passField, gbc);

        main.add(Box.createVerticalStrut(20), gbc);

        JButton registerBtn = new JButton("Register");
        registerBtn.setPreferredSize(new Dimension(250, 40));
        registerBtn.setBackground(new Color(60, 60, 60));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        main.add(registerBtn, gbc);

        JScrollPane scroll = new JScrollPane(main);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(45, 45, 45));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // Actions
        backBtn.addActionListener(e -> {
            previousFrame.setVisible(true);
            dispose();
        });

        registerBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passField.getPassword()).trim();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            registerBtn.setEnabled(false);

            ApiClient apiClient = new ApiClient();
            apiClient.registerUser(username, email, password, response -> {
                SwingUtilities.invokeLater(() -> {
                    if (response.statusCode() == 200 || response.statusCode() == 201) {
                        JOptionPane.showMessageDialog(this, "Registration successful! Please login.");
                        new LoginFrame(this).setVisible(true);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Registration failed: " + response.body(), "Error", JOptionPane.ERROR_MESSAGE);
                        registerBtn.setEnabled(true);
                    }
                });
            }, ex -> SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                registerBtn.setEnabled(true);
            }));
        });
    }

    private JLabel createLabel(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private JTextField createField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setBackground(new Color(60, 60, 60));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setPreferredSize(new Dimension(250, 35));
        field.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true));
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setBackground(new Color(60, 60, 60));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setPreferredSize(new Dimension(250, 35));
        field.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true));
        return field;
    }
}
