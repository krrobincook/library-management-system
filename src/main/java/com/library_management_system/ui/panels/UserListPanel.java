package com.library_management_system.ui.panels;

import com.library_management_system.ui.model.User;
import com.library_management_system.ui.service.ApiClient;
import com.library_management_system.ui.dialogs.UserDetailDialog; // ✅ 1. Import the new dialog

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer; // ✅ 2. Import Consumer

public class UserListPanel extends JPanel {

    private final DefaultTableModel tableModel;
    private final ApiClient apiClient;
    private List<User> userList = new ArrayList<>(); // ✅ 3. Make userList a field

    // ✅ 4. Define listeners for navigation and user actions
    public interface NavigationListener {
        void onBackRequested();
    }
    public interface UserActionListener {
        void onPromoteUser(User user, Consumer<Boolean> onComplete);
    }

    private final UserActionListener userActionListener;

    public UserListPanel(NavigationListener navListener, UserActionListener userActionListener) {
        this.apiClient = new ApiClient();
        this.userActionListener = userActionListener; // ✅ 5. Store the listener
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);

        JButton backButton = new JButton("\u2190 Back to Books");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setContentAreaFilled(false);
        backButton.setBorder(new EmptyBorder(5, 0, 5, 15));
        backButton.addActionListener(e -> navListener.onBackRequested());
        topPanel.add(backButton, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("Registered Users");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(titleLabel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Username", "Email", "Roles"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable userTable = new JTable(tableModel);
        userTable.setRowHeight(28);
        userTable.setFont(new Font("SansSerif", Font.PLAIN, 14));

        add(new JScrollPane(userTable), BorderLayout.CENTER);

        // ✅ 6. Add double-click listener to the table
        userTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = userTable.getSelectedRow();
                    if (row >= 0 && row < userList.size()) {
                        User selectedUser = userList.get(row);
                        openUserDetailDialog(selectedUser);
                    }
                }
            }
        });

        loadUsersFromApi();
    }

    private void openUserDetailDialog(User user) {
        // Create the dialog and pass it the "onPromote" action
        UserDetailDialog dialog = new UserDetailDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                user,
                userToPromote -> {
                    // When the dialog's "Promote" button is clicked, call the action listener
                    // The listener is implemented in DashboardFrame
                    userActionListener.onPromoteUser(userToPromote, success -> {
                        if (success) {
                            loadUsersFromApi(); // Refresh the table on success
                        }
                    });
                }
        );
        dialog.setVisible(true);
    }

    // This method is now public so DashboardFrame can refresh it
    public void loadUsersFromApi() {
        apiClient.getAllUsers(
                users -> {
                    this.userList = users; // Store the loaded users
                    refreshTable(users);
                },
                ex -> JOptionPane.showMessageDialog(this, "Could not load users: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE)
        );
    }

    private void refreshTable(List<User> users) {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            for (User user : users) {
                tableModel.addRow(new Object[]{
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        String.join(", ", user.getRoles())
                });
            }
        });
    }
}