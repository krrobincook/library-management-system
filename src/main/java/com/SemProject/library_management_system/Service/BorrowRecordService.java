package com.SemProject.library_management_system.Service;
import com.SemProject.library_management_system.Entity.Book;
import com.SemProject.library_management_system.Entity.BorrowRecord;
import com.SemProject.library_management_system.Entity.User;
import com.SemProject.library_management_system.Repository.BookRepository;
import com.SemProject.library_management_system.Repository.BorrowRecordRepository;
import com.SemProject.library_management_system.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class BorrowRecordService {
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private UserRepository userRepository;
    public BorrowRecord borrowTheBook(Long bookId){
        Book book = bookRepository.findById(bookId)
                .orElseThrow(()->new RuntimeException("Book not found"));
        if(book.getQuantity()<=0 || !book.getIsAvailable()){
            throw new RuntimeException("Book is not available");
        }
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setBorrowDate(LocalDate.now());
        borrowRecord.setDueDate(LocalDate.now().plusDays(14));
        borrowRecord.setIsReturned(false);
        borrowRecord.setUser(user);
        borrowRecord.setBook(book);
        book.setQuantity(book.getQuantity() - 1);
        if(book.getQuantity() == 0){
            book.setIsAvailable(false);
        }
        bookRepository.save(book);
        return borrowRecordRepository.save(borrowRecord);
    }
    public BorrowRecord returnTheBook(Long borrowRecordId){
        BorrowRecord borrowRecord = borrowRecordRepository.findById(borrowRecordId)
                .orElseThrow(() -> new RuntimeException("Borrow Record not found"));
        if(borrowRecord.getIsReturned()){
            throw new RuntimeException("Book is already returned");
        }
        Book book = borrowRecord.getBook();
        book.setQuantity(book.getQuantity() + 1);
        book.setIsAvailable(true);
        bookRepository.save(book);
        borrowRecord.setReturnDate(LocalDate.now());
        borrowRecord.setIsReturned(true);
        return borrowRecordRepository.save(borrowRecord);
    }

    public List<BorrowRecord> getUserBorrowedBooks() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return borrowRecordRepository.findByUserId(user.getId());
    }
}
