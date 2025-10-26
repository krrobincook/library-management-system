package com.library_management_system.ui;

import com.library_management_system.ui.model.Book;
import com.library_management_system.ui.panels.BookListPanel;
import com.library_management_system.ui.panels.MyBorrowsPanel;
import com.library_management_system.ui.dialogs.BookDetailDialog;
import com.library_management_system.ui.dialogs.AddBookDialog;
import com.library_management_system.ui.dialogs.EditBookDialog;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DashboardFrame extends JFrame {

    private final String token;
    private final List<String> roles;
    private final boolean isAdmin;
    private final String username;
    private final BookListPanel bookListPanel;
    private final JPanel mainPanel;

    public DashboardFrame(String token, List<String> roles, String username) {
        this.token = token;
        this.roles = roles;
        this.username = username;
        this.isAdmin = roles.contains("ADMIN");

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

        // Main panel for dynamic content (BookListPanel or MyBorrowsPanel)
        mainPanel = new JPanel(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);

        // Book list panel
        bookListPanel = new BookListPanel(isAdmin, new BookListPanel.BookActionListener() {
            @Override
            public void onAddBook() {
                new AddBookDialog(DashboardFrame.this, bookListPanel.getListener()).setVisible(true);
            }

            @Override
            public void onEditBook(Book book) {
                new EditBookDialog(DashboardFrame.this, book, bookListPanel.getListener()).setVisible(true);
            }

            @Override
            public void onViewBook(Book book) {
                new BookDetailDialog(DashboardFrame.this, book, isAdmin, bookListPanel.getListener()).setVisible(true);
            }

            @Override
            public void onUpdateBook(Book book) {
                bookListPanel.updateBook(book);
            }

            @Override
            public void onAddNewBook(Book book) {
                bookListPanel.addBook(book);
            }

            @Override
            public void onDeleteBook(Book book) {
                bookListPanel.deleteBook(book);
            }
        });

        mainPanel.add(bookListPanel, BorderLayout.CENTER);

        // Load mock data
        loadBooksMock();
    }

    private JButton createProfileButton(String username) {
        String initial = username.substring(0, 1).toUpperCase();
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
        MyBorrowsPanel myBorrowsPanel = new MyBorrowsPanel();
        mainPanel.add(myBorrowsPanel, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void loadBooksMock() {
        List<Book> mockBooks = new ArrayList<>();
        mockBooks.add(new Book(1L, "Java: The Complete Reference", "Herbert Schildt", "978-1260440232", 7, true, "Comprehensive Java guide."));
        mockBooks.add(new Book(2L, "Clean Code", "Robert C. Martin", "978-0132350884", 4, true, "Write maintainable code."));
        mockBooks.add(new Book(3L, "Head First Design Patterns", "Freeman & Robson", "978-1492078005", 3, false, "Design patterns visually explained."));
        bookListPanel.loadBooks(mockBooks);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf"); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            List<String> roles = List.of("ADMIN"); // Change to ["USER"] to test user
            DashboardFrame dashboard = new DashboardFrame("dummyToken", roles, "Pranay");
            dashboard.setVisible(true);
        });
    }
}
