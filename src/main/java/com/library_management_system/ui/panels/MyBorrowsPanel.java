package com.library_management_system.ui.panels;

import com.library_management_system.ui.model.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MyBorrowsPanel extends JPanel {

    private final JTable borrowTable;
    private final DefaultTableModel tableModel;
    private List<Book> borrowedBooks = new ArrayList<>();

    public MyBorrowsPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("My Borrowed Books");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Title", "Author", "ISBN", "Quantity", "Available"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        borrowTable = new JTable(tableModel);
        borrowTable.setRowHeight(28);
        borrowTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        borrowTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < borrowTable.getColumnCount(); i++)
            borrowTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);

        add(new JScrollPane(borrowTable), BorderLayout.CENTER);

        // Double-click listener to show details and return
        borrowTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = borrowTable.getSelectedRow();
                    if (row >= 0 && row < borrowedBooks.size()) {
                        Book selected = borrowedBooks.get(row);
                        new BorrowedBookDetailDialog(SwingUtilities.getWindowAncestor(MyBorrowsPanel.this), selected, MyBorrowsPanel.this).setVisible(true);
                    }
                }
            }
        });

        // Load mock borrowed books
        loadMockBorrows();
    }

    public void loadMockBorrows() {
        borrowedBooks.clear();
        borrowedBooks.add(new Book(1L, "Clean Code", "Robert C. Martin", "978-0132350884", 1, true, "Borrowed book."));
        borrowedBooks.add(new Book(2L, "Head First Design Patterns", "Freeman & Robson", "978-1492078005", 1, true, "Borrowed book."));
        refreshTable();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (Book b : borrowedBooks)
            tableModel.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getQuantity(), b.isAvailable() ? "Yes" : "No"});
    }

    public void returnBook(Book book) {
        borrowedBooks.remove(book);
        refreshTable();
    }

    public List<Book> getBorrowedBooks() {
        return borrowedBooks;
    }

    // ----------------- Nested Dialog Class -----------------
    public static class BorrowedBookDetailDialog extends JDialog {

        private final Book book;
        private final MyBorrowsPanel parentPanel;

        public BorrowedBookDetailDialog(Window parent, Book book, MyBorrowsPanel parentPanel) {
            super(parent, "Book Details", ModalityType.APPLICATION_MODAL);
            this.book = book;
            this.parentPanel = parentPanel;

            setSize(420, 480);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout(10, 10));
            setResizable(false);

            JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
            form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

            form.add(new JLabel("Title: " + book.getTitle()));
            form.add(new JLabel("Author: " + book.getAuthor()));
            form.add(new JLabel("ISBN: " + book.getIsbn()));
            form.add(new JLabel("Quantity: " + book.getQuantity()));
            form.add(new JLabel("Available: " + (book.isAvailable() ? "Yes" : "No")));
            form.add(new JLabel("Description: " + (book.getDescription() == null ? "" : book.getDescription())));
            form.add(new JLabel("Fine Fee: ₹0.00")); // TODO: Replace with backend call

            add(form, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));

            JButton returnBtn = new JButton("Return");
            returnBtn.setBackground(new Color(204, 0, 0));
            returnBtn.setForeground(Color.WHITE);
            returnBtn.setFocusPainted(false);
            returnBtn.setPreferredSize(new Dimension(120, 36));
            returnBtn.addActionListener(e -> onReturn());

            JButton closeBtn = new JButton("Close");
            closeBtn.setBackground(new Color(128, 128, 128));
            closeBtn.setForeground(Color.WHITE);
            closeBtn.setFocusPainted(false);
            closeBtn.setPreferredSize(new Dimension(120, 36));
            closeBtn.addActionListener(e -> dispose());

            buttons.add(returnBtn);
            buttons.add(closeBtn);

            add(buttons, BorderLayout.SOUTH);
        }

        private void onReturn() {
            // TODO: Call backend API to return the book
            parentPanel.returnBook(book);
            JOptionPane.showMessageDialog(this, "Book returned successfully.", "Returned", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }
    }
}
