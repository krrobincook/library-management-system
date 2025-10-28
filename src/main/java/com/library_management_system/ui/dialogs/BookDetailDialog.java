package com.library_management_system.ui.dialogs;

import com.library_management_system.ui.model.Book;
import com.library_management_system.ui.panels.BookListPanel;

import javax.swing.*;
import java.awt.*;

public class BookDetailDialog extends JDialog {

    private final Book book;
    private final boolean isAdmin;
    private final BookListPanel.BookActionListener listener;

    public BookDetailDialog(JFrame parent, Book book, boolean isAdmin, BookListPanel.BookActionListener listener) {
        super(parent, "Book Details", true);
        this.book = book;
        this.isAdmin = isAdmin;
        this.listener = listener;

        setSize(420, 480);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        setResizable(false);

        Font labelFont = new Font("SansSerif", Font.PLAIN, 15);
        Font titleFont = new Font("SansSerif", Font.BOLD, 15);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 0, 6, 0);

        addRow(content, gbc, titleFont, labelFont, "Title:", book.getTitle());
        addRow(content, gbc, titleFont, labelFont, "Author:", book.getAuthor());
        addRow(content, gbc, titleFont, labelFont, "ISBN:", book.getIsbn());
        addRow(content, gbc, titleFont, labelFont, "Quantity:", String.valueOf(book.getQuantity()));
        addRow(content, gbc, titleFont, labelFont, "Available:", book.isAvailable() ? "Yes" : "No");

        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(titleFont);
        gbc.gridy++;
        content.add(descLabel, gbc);

        JTextArea descArea = new JTextArea(book.getDescription());
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(labelFont);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200,200,200)),
                BorderFactory.createEmptyBorder(8,8,8,8)
        ));
        descArea.setBackground(new Color(250, 250, 250));

        JScrollPane scrollPane = new JScrollPane(descArea);
        scrollPane.setPreferredSize(new Dimension(360, 120));
        gbc.gridy++;
        content.add(scrollPane, gbc);

        add(content, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));

        if (isAdmin) {
            // --- Admin Buttons ---
            JButton editBtn = new JButton("Edit");
            styleButton(editBtn, new Color(0, 122, 204));
            editBtn.addActionListener(e -> { dispose(); listener.onEditBook(book); });

            // ✅ 1. Create the Borrow button for the admin
            JButton borrowBtn = new JButton("Borrow");
            styleButton(borrowBtn, new Color(60, 179, 113));
            if (!book.isAvailable() || book.getQuantity() <= 0) {
                borrowBtn.setEnabled(false);
                borrowBtn.setText("Unavailable");
                borrowBtn.setBackground(Color.GRAY);
            }
            borrowBtn.addActionListener(e -> { listener.onBorrowBook(book); dispose(); });

            JButton deleteBtn = new JButton("Delete");
            styleButton(deleteBtn, new Color(185, 43, 39));
            deleteBtn.addActionListener(e -> {
                int result = JOptionPane.showConfirmDialog(this,"Are you sure you want to delete this book?","Confirm Delete",JOptionPane.YES_NO_OPTION);
                if (result == JOptionPane.YES_OPTION) { listener.onDeleteBook(book); dispose(); }
            });

            buttonPanel.add(editBtn);
            buttonPanel.add(borrowBtn); // ✅ 2. Add the Borrow button to the panel
            buttonPanel.add(deleteBtn);

        } else {
            // --- Non-Admin Button ---
            JButton borrowBtn = new JButton("Borrow This Book");
            styleButton(borrowBtn, new Color(60, 179, 113));
            if (!book.isAvailable() || book.getQuantity() <= 0) {
                borrowBtn.setEnabled(false);
                borrowBtn.setText("Not Available");
                borrowBtn.setBackground(Color.GRAY);
            }
            borrowBtn.addActionListener(e -> { listener.onBorrowBook(book); dispose(); });
            buttonPanel.add(borrowBtn);
        }

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, Font titleFont, Font valueFont, String title, String value) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleFont);
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(valueFont);
        row.add(titleLabel);
        row.add(valueLabel);

        panel.add(row, gbc);
        gbc.gridy++;
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
    }
}