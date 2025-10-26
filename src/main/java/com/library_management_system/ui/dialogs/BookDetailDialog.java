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

        setSize(400, 450);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        setResizable(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        addLabel(content, "Title:", book.getTitle());
        addLabel(content, "Author:", book.getAuthor());
        addLabel(content, "ISBN:", book.getIsbn());
        addLabel(content, "Quantity:", String.valueOf(book.getQuantity()));
        addLabel(content, "Available:", book.isAvailable() ? "Yes" : "No");

        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(descLabel);

        JTextArea descArea = new JTextArea(book.getDescription());
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBackground(new Color(245, 245, 245));
        content.add(new JScrollPane(descArea));

        add(content, BorderLayout.CENTER);

        if (isAdmin) {
            JPanel buttonPanel = new JPanel();

            JButton editBtn = new JButton("Edit");
            editBtn.setBackground(new Color(0, 102, 204));
            editBtn.setForeground(Color.WHITE);
            editBtn.setFocusPainted(false);
            editBtn.addActionListener(e -> {
                dispose();
                listener.onEditBook(book); // ✅ Opens Edit dialog
            });

            JButton deleteBtn = new JButton("Delete");
            deleteBtn.setBackground(new Color(178, 34, 34));
            deleteBtn.setForeground(Color.WHITE);
            deleteBtn.setFocusPainted(false);
            deleteBtn.addActionListener(e -> {
                int result = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete this book?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION
                );
                if (result == JOptionPane.YES_OPTION) {
                    listener.onDeleteBook(book); // ✅ Removes book
                    dispose();
                }
            });

            buttonPanel.add(editBtn);
            buttonPanel.add(deleteBtn);
            add(buttonPanel, BorderLayout.SOUTH);
        }
    }

    private void addLabel(JPanel panel, String title, String value) {
        JLabel label = new JLabel(title + " " + value);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
    }
}
