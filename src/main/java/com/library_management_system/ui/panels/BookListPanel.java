package com.library_management_system.ui.panels;

import com.library_management_system.ui.model.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BookListPanel extends JPanel {

    private final DefaultTableModel tableModel;
    private final JTable bookTable;
    private List<Book> books = new ArrayList<>();
    private final boolean isAdmin;
    private final BookActionListener listener;

    // The listener interface is updated to include search and clear actions.
    public interface BookActionListener {
        void onAddBook();
        void onEditBook(Book book);
        void onDeleteBook(Book book);
        void onViewBook(Book book);
        void onUpdateBook(Book book);
        void onAddNewBook(Book book);
        void onBorrowBook(Book book);
        void onSearchBook(String title);
        void onClearSearch();
    }

    public BookListPanel(boolean isAdmin, BookActionListener listener) {
        this.isAdmin = isAdmin;
        this.listener = listener;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top panel now holds the title, search components, and add button.
        JPanel topPanel = new JPanel(new BorderLayout(20, 0));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel title = new JLabel("Available Books");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        topPanel.add(title, BorderLayout.WEST);

        // A dedicated panel for the search bar and its buttons.
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setBackground(Color.WHITE);

        JTextField searchField = new JTextField(25);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchPanel.add(searchField);

        JButton searchBtn = new JButton("Search");
        searchBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        searchBtn.addActionListener(e -> {
            String searchText = searchField.getText().trim();
            if (!searchText.isEmpty()) {
                listener.onSearchBook(searchText);
            }
        });
        searchPanel.add(searchBtn);

        JButton clearBtn = new JButton("Clear");
        clearBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            listener.onClearSearch();
        });
        searchPanel.add(clearBtn);

        topPanel.add(searchPanel, BorderLayout.CENTER);

        // The "Add Book" button for admins is placed on the far right.
        if (isAdmin) {
            JButton addBtn = new JButton("Add Book");
            addBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
            addBtn.setBackground(new Color(60, 179, 113));
            addBtn.setForeground(Color.WHITE);
            addBtn.setFocusPainted(false);
            addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addBtn.addActionListener(e -> listener.onAddBook());
            topPanel.add(addBtn, BorderLayout.EAST);
        }

        add(topPanel, BorderLayout.NORTH);

        // Table setup (unchanged)
        tableModel = new DefaultTableModel(new Object[]{"ID", "Title", "Author", "ISBN", "Quantity", "Available"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        bookTable = new JTable(tableModel);
        bookTable.setRowHeight(28);
        bookTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        bookTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < bookTable.getColumnCount(); i++)
            bookTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);

        add(new JScrollPane(bookTable), BorderLayout.CENTER);

        // Double-click listener (unchanged)
        bookTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = bookTable.getSelectedRow();
                    if (row >= 0 && row < books.size()) {
                        Book selected = books.get(row);
                        listener.onViewBook(selected);
                    }
                }
            }
        });
    }

    // This public method allows the DashboardFrame to update the table
    // with either the full list or search results.
    public void loadBooks(List<Book> books) {
        this.books = books;
        tableModel.setRowCount(0);
        for (Book b : books)
            tableModel.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getQuantity(), b.isAvailable() ? "Yes" : "No"});
    }

    public void addBook(Book book) {
        books.add(book);
        tableModel.addRow(new Object[]{book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), book.getQuantity(), book.isAvailable() ? "Yes" : "No"});
    }

    public void updateBook(Book book) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == book.getId()) {
                books.set(i, book);
                tableModel.setValueAt(book.getTitle(), i, 1);
                tableModel.setValueAt(book.getAuthor(), i, 2);
                tableModel.setValueAt(book.getIsbn(), i, 3);
                tableModel.setValueAt(book.getQuantity(), i, 4);
                tableModel.setValueAt(book.isAvailable() ? "Yes" : "No", i, 5);
                return;
            }
        }
    }

    public void deleteBook(Book book) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == book.getId()) {
                books.remove(i);
                tableModel.removeRow(i);
                return;
            }
        }
    }

    public long getNextMockId() {
        return books.stream()
                .mapToLong(Book::getId)
                .max()
                .orElse(0L) + 1L;
    }

    public BookActionListener getListener() {
        return listener;
    }
}