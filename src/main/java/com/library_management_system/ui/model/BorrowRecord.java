package com.library_management_system.ui.model;

// This class represents a single borrowed book record from the backend API.
public class BorrowRecord {
    private long id;
    private Book book; // The nested book object
    private String borrowDate;
    private String dueDate;
    private boolean isReturned;
    private double fine;

    // Getters and setters for all fields...
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public String getBorrowDate() { return borrowDate; }
    public void setBorrowDate(String borrowDate) { this.borrowDate = borrowDate; }
    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public boolean isReturned() { return isReturned; }
    public void setReturned(boolean returned) { isReturned = returned; }
    public double getFine() { return fine; }
    public void setFine(double fine) { this.fine = fine; }
}