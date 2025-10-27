package com.library_management_system.ui.panels;

import com.library_management_system.ui.model.BorrowRecord;
import com.library_management_system.ui.service.ApiClient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MyBorrowsPanel extends JPanel {

    private final JTable borrowTable;
    private final DefaultTableModel tableModel;
    private List<BorrowRecord> borrowRecords = new ArrayList<>(); // ✅ CORRECTED: Use a list of BorrowRecord
    private final ApiClient apiClient;

    public interface NavigationListener {
        void onBackRequested();
    }

    public MyBorrowsPanel(NavigationListener listener) {
        this.apiClient = new ApiClient();
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);

        JButton backButton = new JButton("\u2190 Back to Books");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setBorder(new EmptyBorder(5, 0, 5, 15));
        backButton.setContentAreaFilled(false);
        backButton.addActionListener(e -> listener.onBackRequested());
        topPanel.add(backButton, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("My Borrowing History");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(titleLabel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"Book Title", "Author", "Borrowed Date", "Due Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        borrowTable = new JTable(tableModel);
        borrowTable.setRowHeight(28);
        borrowTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        borrowTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        borrowTable.setDefaultRenderer(Object.class, new BorrowStatusRenderer());

        add(new JScrollPane(borrowTable), BorderLayout.CENTER);

        borrowTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = borrowTable.getSelectedRow();
                    // ✅ CORRECTED: Check against the borrowRecords list
                    if (row >= 0 && row < borrowRecords.size()) {
                        // ✅ CORRECTED: Get a BorrowRecord object from the list
                        BorrowRecord selected = borrowRecords.get(row);
                        new BorrowedBookDetailDialog(SwingUtilities.getWindowAncestor(MyBorrowsPanel.this), selected, MyBorrowsPanel.this).setVisible(true);
                    }
                }
            }
        });

        loadDataFromApi();
    }

    private void loadDataFromApi() {
        apiClient.getUserBorrowedBooks(
                records -> SwingUtilities.invokeLater(() -> {
                    this.borrowRecords = records;
                    refreshTable();
                }),
                ex -> SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this, "Error loading borrowed books: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE)
                )
        );
    }

    public void refreshTable() {
        borrowRecords.sort(Comparator.comparing(BorrowRecord::isReturned));
        tableModel.setRowCount(0);
        for (BorrowRecord record : borrowRecords) {
            tableModel.addRow(new Object[]{
                    record.getBook().getTitle(),
                    record.getBook().getAuthor(),
                    record.getBorrowDate(),
                    record.getDueDate(),
                    record.isReturned() ? "Returned" : "Borrowed"
            });
        }
    }

    public void handleReturn(BorrowRecord record) {
        apiClient.returnBook(record.getId(),
                response -> SwingUtilities.invokeLater(() -> {
                    if (response.statusCode() == 200) {
                        JOptionPane.showMessageDialog(this, "Book returned successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadDataFromApi();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to return book: " + response.body(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }),
                ex -> SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this, "API Error while returning book: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE)
                )
        );
    }

    private static class BorrowStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = (String) table.getModel().getValueAt(row, 4);
            if ("Returned".equals(status)) {
                c.setForeground(Color.GRAY);
            } else {
                c.setForeground(Color.BLACK);
            }
            if (isSelected) {
                c.setBackground(table.getSelectionBackground());
                c.setForeground(table.getSelectionForeground());
            } else {
                c.setBackground(table.getBackground());
            }
            return c;
        }
    }

    public static class BorrowedBookDetailDialog extends JDialog {
        private final BorrowRecord record;
        private final MyBorrowsPanel parentPanel;

        public BorrowedBookDetailDialog(Window parent, BorrowRecord record, MyBorrowsPanel parentPanel) {
            super(parent, "Borrowed Book Details", ModalityType.APPLICATION_MODAL);
            this.record = record;
            this.parentPanel = parentPanel;

            setSize(420, 350);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout(10, 10));
            setResizable(false);

            JPanel form = new JPanel();
            form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
            form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

            addDetail(form, "Title:", record.getBook().getTitle());
            addDetail(form, "Author:", record.getBook().getAuthor());
            addDetail(form, "Borrowed Date:", record.getBorrowDate());
            addDetail(form, "Due Date:", record.getDueDate());
            addDetail(form, "Status:", record.isReturned() ? "Returned" : "Borrowed");
            addDetail(form, "Fine:", "₹" + String.format("%.2f", record.getFine()));

            add(form, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
            JButton returnBtn = new JButton("Return Book");
            returnBtn.setBackground(new Color(60, 179, 113));
            returnBtn.setForeground(Color.WHITE);
            returnBtn.setFocusPainted(false);
            returnBtn.setPreferredSize(new Dimension(140, 36));
            returnBtn.addActionListener(e -> onReturn());

            if (record.isReturned()) {
                returnBtn.setEnabled(false);
                returnBtn.setText("Already Returned");
            }

            buttons.add(returnBtn);
            add(buttons, BorderLayout.SOUTH);
        }

        private void addDetail(JPanel panel, String title, String value) {
            JLabel label = new JLabel( "<html><b>" + title + "</b> " + value + "</html>");
            label.setFont(new Font("SansSerif", Font.PLAIN, 14));
            panel.add(label);
            panel.add(Box.createVerticalStrut(10));
        }

        private void onReturn() {
            parentPanel.handleReturn(record);
            dispose();
        }
    }
}