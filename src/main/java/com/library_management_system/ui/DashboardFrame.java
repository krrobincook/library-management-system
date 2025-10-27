package com.library_management_system.ui;

import com.library_management_system.ui.model.Book;
import com.library_management_system.ui.panels.BookListPanel;
import com.library_management_system.ui.panels.MyBorrowsPanel;
import com.library_management_system.ui.dialogs.BookDetailDialog;
import com.library_management_system.ui.dialogs.AddBookDialog;
import com.library_management_system.ui.dialogs.EditBookDialog;
import com.library_management_system.ui.service.ApiClient;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardFrame extends JFrame {

    private final String token;
    private final List<String> roles;
    private final boolean isAdmin;
    private final String username;
    private final BookListPanel bookListPanel;
    private final JPanel mainPanel;
    private final ApiClient apiClient;

    public DashboardFrame(String token, List<String> roles, String username) {
        this.token = token;
        this.roles = roles;
        this.username = username;
        this.isAdmin = roles.contains("ADMIN");
        this.apiClient = new ApiClient();

        setTitle("Library - Dashboard");
        setExtendedState(MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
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

        // Main panel
        mainPanel = new JPanel(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);

        // Book panel
        bookListPanel = new BookListPanel(isAdmin, new BookListPanel.BookActionListener() {
            @Override
            public void onAddBook() {
                long nextId = bookListPanel.getNextMockId();
                AddBookDialog dialog = new AddBookDialog(DashboardFrame.this, bookListPanel.getListener(), nextId);
                dialog.setVisible(true);
            }

            @Override
            public void onEditBook(Book book) {
                EditBookDialog dialog = new EditBookDialog(DashboardFrame.this, book, bookListPanel.getListener());
                dialog.setVisible(true);
            }

            @Override
            public void onViewBook(Book book) {
                new BookDetailDialog(DashboardFrame.this, book, isAdmin, bookListPanel.getListener()).setVisible(true);
            }

            @Override
            public void onUpdateBook(Book book) {
                // Update backend
                apiClient.updateBook(book, updatedBook -> SwingUtilities.invokeLater(() -> bookListPanel.updateBook(updatedBook)),
                        ex -> showError("Failed to update book: " + ex.getMessage()));
            }

            @Override
            public void onAddNewBook(Book book) {
                // Add to backend
                apiClient.addBook(book, addedBook -> SwingUtilities.invokeLater(() -> bookListPanel.addBook(addedBook)),
                        ex -> showError("Failed to add book: " + ex.getMessage()));
            }

            @Override
            public void onDeleteBook(Book book) {
                // Delete from backend
                apiClient.deleteBook(book.getId(),
                        response -> SwingUtilities.invokeLater(() -> bookListPanel.deleteBook(book)),
                        ex -> showError("Failed to delete book: " + ex.getMessage()));

            }
        });

        mainPanel.add(bookListPanel, BorderLayout.CENTER);
        loadBooksFromApi();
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
        mainPanel.add(new MyBorrowsPanel(), BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
