package com.library_management_system.ui.dialogs;

import com.library_management_system.ui.model.User;
import com.library_management_system.ui.panels.UserListPanel;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class UserDetailDialog extends JDialog {

    public UserDetailDialog(Frame parent, User user, Consumer<User> onPromote) {
        super(parent, "User Details", true);
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        addDetail(form, "User ID:", String.valueOf(user.getId()));
        addDetail(form, "Username:", user.getUsername());
        addDetail(form, "Email:", user.getEmail());
        addDetail(form, "Roles:", String.join(", ", user.getRoles()));

        add(form, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton promoteButton = new JButton("Make Admin");
        promoteButton.setBackground(new Color(218, 165, 32)); // A "gold" color for promotion
        promoteButton.setForeground(Color.BLACK);
        promoteButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        promoteButton.setFocusPainted(false);

        // Check if user is already an admin
        if (user.getRoles().contains("ROLE_ADMIN")) {
            promoteButton.setText("Already an Admin");
            promoteButton.setEnabled(false);
        }

        promoteButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to make this user an admin?",
                    "Confirm Promotion",
                    JOptionPane.YES_NO_OPTION
            );
            if (result == JOptionPane.YES_OPTION) {
                onPromote.accept(user); // Trigger the promotion
                dispose();
            }
        });

        buttonPanel.add(promoteButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addDetail(JPanel panel, String title, String value) {
        JLabel label = new JLabel( "<html><b>" + title + "</b> " + value + "</html>");
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        panel.add(label);
        panel.add(Box.createVerticalStrut(10));
    }
}