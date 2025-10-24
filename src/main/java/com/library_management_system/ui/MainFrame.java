package com.library_management_system.ui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Library Management System - Welcome");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(45, 45, 45));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weightx = 1.0;

        // Top glue
        gbc.weighty = 1.0;
        mainPanel.add(Box.createVerticalGlue(), gbc);
        gbc.weighty = 0;

        // Icon
        JLabel iconLabel = new JLabel();
        try {
            URL iconUrl = getClass().getClassLoader().getResource("icon.png");
            if (iconUrl != null) {
                ImageIcon icon = new ImageIcon(iconUrl);
                Image scaled = icon.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
                iconLabel.setIcon(new ImageIcon(scaled));
            } else {
                iconLabel.setText("📖");
                iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
            }
        } catch (Exception e) {
            iconLabel.setText("📖");
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        }
        gbc.insets = new Insets(0, 0, 20, 0);
        mainPanel.add(iconLabel, gbc);

        // Title
        JLabel title = new JLabel("Library Management System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        gbc.insets = new Insets(0, 0, 10, 0);
        mainPanel.add(title, gbc);

        // Info text
        JLabel info = new JLabel("<html><center>Welcome! Please select your role to proceed.<br>" +
                "Manage books, track borrows, and handle your library account with ease.</center></html>");
        info.setFont(new Font("Arial", Font.PLAIN, 18));
        info.setForeground(Color.LIGHT_GRAY);
        gbc.insets = new Insets(0, 0, 30, 0);
        mainPanel.add(info, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);

        JButton userButton = new JButton("User Login");
        JButton adminButton = new JButton("Admin Login");
        Dimension btnSize = new Dimension(200, 50);

        userButton.setPreferredSize(btnSize);
        userButton.setBackground(new Color(60, 60, 60));
        userButton.setForeground(Color.WHITE);
        userButton.setFocusPainted(false);  // Removes focus rectangle

        adminButton.setPreferredSize(btnSize);
        adminButton.setBackground(new Color(60, 60, 60));
        adminButton.setForeground(Color.WHITE);
        adminButton.setFocusPainted(false);  // Removes focus rectangle

        buttonPanel.add(userButton);
        buttonPanel.add(adminButton);
        gbc.insets = new Insets(0, 0, 0, 0);
        mainPanel.add(buttonPanel, gbc);

        // Bottom glue
        gbc.weighty = 1.0;
        mainPanel.add(Box.createVerticalGlue(), gbc);

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(45, 45, 45));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        userButton.addActionListener(e -> openLoginFrame(false));
        adminButton.addActionListener(e -> openLoginFrame(true));
    }

    private void openLoginFrame(boolean isAdmin) {
        LoginFrame loginFrame = new LoginFrame(this);
        loginFrame.setVisible(true);
        setVisible(false);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.setProperty("awt.useSystemAAFontSettings","on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
