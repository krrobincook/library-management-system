package com.library_management_system.ui;

import com.library_management_system.ui.model.Book;
import com.library_management_system.ui.model.User;
import com.library_management_system.ui.panels.BookListPanel;
import com.library_management_system.ui.panels.MyBorrowsPanel;
import com.library_management_system.ui.panels.UserListPanel;
import com.library_management_system.ui.dialogs.BookDetailDialog;
import com.library_management_system.ui.dialogs.AddBookDialog;
import com.library_management_system.ui.dialogs.EditBookDialog;
import com.library_management_system.ui.service.ApiClient;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class DashboardFrame extends JFrame {

    private final String token;
    private final List<String> roles;
    private final boolean isAdmin;
    private final String username;
    private final BookListPanel bookListPanel;
    private final JPanel mainPanel;
    private final ApiClient apiClient;
    private UserListPanel userListPanel;

    public DashboardFrame(String token, List<String> roles, String username) {
        this.token = token;
        this.roles = roles;
        this.username = username;
        this.isAdmin = roles.contains("ROLE_ADMIN");
        this.apiClient = new ApiClient();

        setTitle("Library - Dashboard");
        setExtendedState(MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(35, 35, 35));
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JLabel titleLabel = new JLabel("Welcome to Library");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.add(titleLabel, BorderLayout.WEST);

        JButton profileBtn = createProfileButton(username);
        profileBtn.addActionListener(e -> showProfileMenu(profileBtn));
        header.add(profileBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        mainPanel = new JPanel(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);

        // Initialize BookListPanel with all its action listeners
        bookListPanel = new BookListPanel(isAdmin, new BookListPanel.BookActionListener() {
            @Override
            public void onAddBook() {
                new AddBookDialog(DashboardFrame.this, this, bookListPanel.getNextMockId()).setVisible(true);
            }
            @Override
            public void onEditBook(Book book) {
                new EditBookDialog(DashboardFrame.this, book, this).setVisible(true);
            }
            @Override
            public void onViewBook(Book book) {
                new BookDetailDialog(DashboardFrame.this, book, isAdmin, this).setVisible(true);
            }
            @Override
            public void onUpdateBook(Book book) {
                apiClient.updateBook(book, updatedBook -> SwingUtilities.invokeLater(() -> bookListPanel.updateBook(updatedBook)),
                        ex -> showError("Failed to update book: " + ex.getMessage()));
            }
            @Override
            public void onAddNewBook(Book book) {
                apiClient.addBook(book, addedBook -> SwingUtilities.invokeLater(() -> bookListPanel.addBook(addedBook)),
                        ex -> showError("Failed to add book: " + ex.getMessage()));
            }
            @Override
            public void onDeleteBook(Book book) {
                apiClient.deleteBook(book.getId(),
                        response -> SwingUtilities.invokeLater(() -> {
                            if (response.statusCode() == 200) {
                                bookListPanel.deleteBook(book);
                                JOptionPane.showMessageDialog(DashboardFrame.this, "Book deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                showError("Could not delete book. Server says: " + response.body());
                            }
                        }),
                        ex -> showError("Failed to delete book: " + ex.getMessage())
                );
            }
            @Override
            public void onBorrowBook(Book book) {
                apiClient.borrowBook(book.getId(),
                        response -> SwingUtilities.invokeLater(() -> {
                            if (response.statusCode() == 200) {
                                JOptionPane.showMessageDialog(DashboardFrame.this, "Book borrowed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                                loadBooksFromApi();
                            } else {
                                showError("Failed to borrow book: " + response.body());
                            }
                        }),
                        ex -> showError("Error borrowing book: " + ex.getMessage())
                );
            }

            // ✅ MOVED: The search methods are now correctly placed inside the listener
            @Override
            public void onSearchBook(String title) {
                apiClient.searchBooks(title,
                        books -> SwingUtilities.invokeLater(() -> bookListPanel.loadBooks(books)),
                        ex -> showError("Search failed: " + ex.getMessage())
                );
            }

            @Override
            public void onClearSearch() {
                loadBooksFromApi();
            }
        }); // ✅ The listener implementation block ends here.

        showBookListPanel();
    }

    private void loadBooksFromApi() {
        mainPanel.removeAll();
        JLabel loadingLabel = new JLabel("Loading books...", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        mainPanel.add(loadingLabel, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();

        apiClient.getAllBooks(books -> SwingUtilities.invokeLater(() -> {
            mainPanel.removeAll();
            if (books.isEmpty()) {
                JLabel emptyLabel = new JLabel("No books found", SwingConstants.CENTER);
                emptyLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
                mainPanel.add(emptyLabel, BorderLayout.CENTER);
            } else {
                bookListPanel.loadBooks(books);
                mainPanel.add(bookListPanel, BorderLayout.CENTER);
            }
            mainPanel.revalidate();
            mainPanel.repaint();
        }), ex -> SwingUtilities.invokeLater(() -> showError("Failed to load books: " + ex.getMessage())));
    }

    private JButton createProfileButton(String username) {
        String initial = (username != null && !username.isEmpty()) ? username.substring(0, 1).toUpperCase() : "?";
        JButton btn = new JButton(initial);
        btn.setPreferredSize(new Dimension(38, 38));
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(70, 70, 70));
        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2, true));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showProfileMenu(Component invoker) {
        JPopupMenu menu = new JPopupMenu();
        if (isAdmin) {
            JMenuItem usersItem = new JMenuItem("Users");
            usersItem.addActionListener(e -> openUserListPanel());
            menu.add(usersItem);
        }
        JMenuItem myBorrowsItem = new JMenuItem("My Borrows");
        myBorrowsItem.addActionListener(e -> openMyBorrowsPanel());
        menu.add(myBorrowsItem);
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> {
            dispose();
            new LoginFrame(null).setVisible(true);
        });
        menu.add(logoutItem);
        menu.show(invoker, 0, invoker.getHeight());
    }

    private void openMyBorrowsPanel() {
        mainPanel.removeAll();
        mainPanel.add(new MyBorrowsPanel(this::showBookListPanel), BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void openUserListPanel() {
        mainPanel.removeAll();
        UserListPanel.UserActionListener userActionListener = (user, onComplete) ->
                apiClient.promoteUserToAdmin(user.getId(),
                        updatedUser -> SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(DashboardFrame.this,
                                    user.getUsername() + " has been promoted to Admin.",
                                    "Promotion Successful",
                                    JOptionPane.INFORMATION_MESSAGE);
                            onComplete.accept(true);
                        }),
                        ex -> SwingUtilities.invokeLater(() -> {
                            showError("Failed to promote user: " + ex.getMessage());
                            onComplete.accept(false);
                        })
                );
        userListPanel = new UserListPanel(this::showBookListPanel, userActionListener);
        mainPanel.add(userListPanel, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void showBookListPanel() {
        mainPanel.removeAll();
        mainPanel.add(bookListPanel, BorderLayout.CENTER);
        loadBooksFromApi();
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}