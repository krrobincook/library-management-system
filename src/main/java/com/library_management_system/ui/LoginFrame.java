package com.library_management_system.ui;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JFrame previousFrame;
    private JTextField userField;
    private JPasswordField passField;

    public LoginFrame(JFrame previousFrame) {
        this.previousFrame = previousFrame;

        setTitle("Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header with back button
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(new Color(45, 45, 45));
        header.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));
        JButton backBtn = new JButton("\u2190 Back");
        backBtn.setPreferredSize(new Dimension(100, 40));
        backBtn.setBackground(new Color(60, 60, 60));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false); // No focus rectangle
        header.add(backBtn);
        add(header, BorderLayout.NORTH);

        // Main panel
        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(new Color(45, 45, 45));
        main.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);

        main.add(createLabel("Login", 32, true, Color.WHITE), gbc);
        main.add(Box.createVerticalStrut(20), gbc);

        main.add(createLabel("Username:", 18, false, Color.LIGHT_GRAY), gbc);
        userField = createField();
        main.add(userField, gbc);

        main.add(createLabel("Password:", 18, false, Color.LIGHT_GRAY), gbc);
        passField = createPasswordField();
        main.add(passField, gbc);

        main.add(Box.createVerticalStrut(20), gbc);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Go to Register");
        Dimension btnSize = new Dimension(250, 40);

        loginBtn.setPreferredSize(btnSize);
        loginBtn.setBackground(new Color(60, 60, 60));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);

        registerBtn.setPreferredSize(btnSize);
        registerBtn.setBackground(new Color(60, 60, 60));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);

        main.add(loginBtn, gbc);
        main.add(Box.createVerticalStrut(10), gbc);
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

        loginBtn.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());
            System.out.println("Login attempt: " + username + " / " + password);
            JOptionPane.showMessageDialog(this, "Login button clicked!");
        });

        registerBtn.addActionListener(e -> {
            RegisterFrame registerFrame = new RegisterFrame(this);
            registerFrame.setVisible(true);
            dispose();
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
