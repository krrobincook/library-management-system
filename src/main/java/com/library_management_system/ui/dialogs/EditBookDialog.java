package com.library_management_system.ui.dialogs;

import com.library_management_system.ui.model.Book;
import com.library_management_system.ui.panels.BookListPanel;

import javax.swing.*;
import java.awt.*;

public class EditBookDialog extends JDialog {

    private final JTextField titleField;
    private final JTextField authorField;
    private final JTextField isbnField;
    private final JTextField quantityField;
    private final JTextArea descriptionArea;
    private final JCheckBox availableCheck;

    private final Book book;
    private final BookListPanel.BookActionListener listener;

    public EditBookDialog(JFrame parent, Book book, BookListPanel.BookActionListener listener) {
        super(parent, "Edit Book", true);
        this.book = book;
        this.listener = listener;

        setSize(420, 540);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        titleField = new JTextField(book.getTitle());
        authorField = new JTextField(book.getAuthor());
        isbnField = new JTextField(book.getIsbn());
        quantityField = new JTextField(String.valueOf(book.getQuantity()));
        descriptionArea = new JTextArea(book.getDescription() == null ? "" : book.getDescription(), 6, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        availableCheck = new JCheckBox("Available", book.isAvailable());

        form.add(new JLabel("Title:")); form.add(titleField);
        form.add(new JLabel("Author:")); form.add(authorField);
        form.add(new JLabel("ISBN:")); form.add(isbnField);
        form.add(new JLabel("Quantity:")); form.add(quantityField);
        form.add(new JLabel("Description:")); form.add(new JScrollPane(descriptionArea));
        form.add(availableCheck);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));

        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(0, 102, 204));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setPreferredSize(new Dimension(120, 36));
        saveBtn.addActionListener(e -> onSave());

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(new Color(204, 0, 0));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);
        deleteBtn.setPreferredSize(new Dimension(120, 36));
        deleteBtn.addActionListener(e -> onDelete());

        buttons.add(saveBtn);
        buttons.add(deleteBtn);

        add(buttons, BorderLayout.SOUTH);
    }

    private void onSave() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn = isbnField.getText().trim();
        String qtyText = quantityField.getText().trim();
        String desc = descriptionArea.getText().trim();

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty() || qtyText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill Title, Author, ISBN and Quantity.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyText);
            if (qty < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a non-negative integer.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setQuantity(qty);
        book.setDescription(desc);
        book.setAvailable(availableCheck.isSelected());

        listener.onUpdateBook(book);
        JOptionPane.showMessageDialog(this, "Book updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private void onDelete() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this book?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            listener.onDeleteBook(book);
            JOptionPane.showMessageDialog(this, "Book deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }
    }
}
