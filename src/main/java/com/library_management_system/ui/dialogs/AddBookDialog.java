package com.library_management_system.ui.dialogs;

import com.library_management_system.ui.model.Book;
import com.library_management_system.ui.panels.BookListPanel;

import javax.swing.*;
import java.awt.*;

public class AddBookDialog extends JDialog {

    private final JTextField titleField;
    private final JTextField authorField;
    private final JTextField isbnField;
    private final JTextField quantityField;
    private final JTextArea descriptionArea;
    private final JCheckBox availableCheck;

    private final BookListPanel.BookActionListener listener;
    private final long nextId; // Field to store the next ID

    /**
     * Constructor updated to accept the 'nextId'.
     */
    public AddBookDialog(JFrame parent, BookListPanel.BookActionListener listener, long nextId) {
        super(parent, "Add Book", true);
        this.listener = listener;
        this.nextId = nextId; // Store the ID

        setSize(420, 540);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        titleField = new JTextField();
        authorField = new JTextField();
        isbnField = new JTextField();
        quantityField = new JTextField();
        descriptionArea = new JTextArea(6, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        availableCheck = new JCheckBox("Available", true);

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

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(128, 128, 128));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setPreferredSize(new Dimension(120, 36));
        cancelBtn.addActionListener(e -> dispose());

        buttons.add(saveBtn);
        buttons.add(cancelBtn);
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

        // Use the 'nextId' field that was passed into the constructor
        Book book = new Book(this.nextId, title, author, isbn, qty, availableCheck.isSelected(), desc);

        listener.onAddNewBook(book);

        JOptionPane.showMessageDialog(this, "Book added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}

