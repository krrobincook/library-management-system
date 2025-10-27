package com.library_management_system.ui.panels;

import com.library_management_system.ui.model.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BookListPanel extends JPanel {

    private final DefaultTableModel tableModel;
    private final JTable bookTable;
    private List<Book> books = new ArrayList<>();
    private final boolean isAdmin;
    private final BookActionListener listener;

    public interface BookActionListener {
        void onAddBook();
        void onEditBook(Book book);
        void onDeleteBook(Book book);
        void onViewBook(Book book);
        void onUpdateBook(Book book);
        void onAddNewBook(Book book);
    }

    public BookListPanel(boolean isAdmin, BookActionListener listener) {
        this.isAdmin = isAdmin;
        this.listener = listener;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Available Books");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        topPanel.add(title, BorderLayout.WEST);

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

        // Table setup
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

        // Double click listener
        bookTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = bookTable.getSelectedRow();
                    if (row >= 0 && row < books.size()) {
                        Book selected = books.get(row);
                        if (isAdmin) listener.onEditBook(selected);
                        else listener.onViewBook(selected);
                    }
                }
            }
        });
    }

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
        // Find book by ID, not by object reference, as it might be a new object
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == book.getId()) {
                books.set(i, book); // Update the list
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

    /**
     * This method is correct. The error in your IDE is likely a typo.
     * It should be Book::getId (a method reference), not b.getId() or b::getId.
     */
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

