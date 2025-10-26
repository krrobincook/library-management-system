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
            // Updated to handle potential scaling issues and maintain aspect ratio
            URL iconUrl = getClass().getClassLoader().getResource("icon.png");
            if (iconUrl != null) {
                ImageIcon icon = new ImageIcon(iconUrl);
                Image img = icon.getImage();
                // Scale to 64px height, maintaining aspect ratio
                Image scaled = img.getScaledInstance(-1, 64, Image.SCALE_SMOOTH);
                iconLabel.setIcon(new ImageIcon(scaled));
            } else {
                iconLabel.setText("📖"); // Fallback emoji
                iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
                iconLabel.setForeground(Color.WHITE);
            }
        } catch (Exception e) {
            iconLabel.setText("📖"); // Fallback emoji
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
            iconLabel.setForeground(Color.WHITE);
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
        JLabel info = new JLabel("<html><center>Welcome! Please press Enter to proceed to login.<br>" +
                "Manage books, track borrows, and handle your library account with ease.</center></html>", SwingConstants.CENTER);
        info.setFont(new Font("Arial", Font.PLAIN, 18));
        info.setForeground(Color.LIGHT_GRAY);
        gbc.insets = new Insets(0, 0, 30, 0);
        mainPanel.add(info, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);

        // Replaced two buttons with a single "Enter" button
        JButton enterButton = new JButton("Enter Library");
        Dimension btnSize = new Dimension(220, 50); // Made button slightly wider

        enterButton.setPreferredSize(btnSize);
        enterButton.setBackground(new Color(60, 60, 60));
        enterButton.setForeground(Color.WHITE);
        enterButton.setFont(new Font("Arial", Font.BOLD, 16));
        enterButton.setFocusPainted(false);  // Removes focus rectangle
        enterButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(enterButton);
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
        // Updated to call the simplified openLoginFrame()
        enterButton.addActionListener(e -> openLoginFrame());
    }

    // Simplified the method - no admin boolean needed
    private void openLoginFrame() {
        // We assume LoginFrame has a constructor that takes the previous frame
        // for the "back" button functionality.
        LoginFrame loginFrame = new LoginFrame(this);
        loginFrame.setVisible(true);
        setVisible(false);
    }

    public static void main(String[] args) {
        try {
            // Using MetalLookAndFeel for the "chalky" feel
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Enable anti-aliasing for smoother text
        System.setProperty("awt.useSystemAAFontSettings","on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}

