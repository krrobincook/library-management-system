package com.library_management_system.backend.Service;
import com.library_management_system.backend.Entity.Book;
import com.library_management_system.backend.Entity.BorrowRecord;
import com.library_management_system.backend.Entity.User;
import com.library_management_system.backend.Repository.BookRepository;
import com.library_management_system.backend.Repository.BorrowRecordRepository;
import com.library_management_system.backend.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BorrowRecordService {
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;
    @Autowired
    private UserRepository userRepository;
    private static final double FINE_PER_DAY = 5.0;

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
        borrowRecord.setFine(0.0);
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
        LocalDate returnDate = LocalDate.now();
        borrowRecord.setReturnDate(returnDate);
        borrowRecord.setIsReturned(true);

        LocalDate dueDate = borrowRecord.getDueDate();
        if(returnDate.isAfter(dueDate)){
            long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
            double fine = daysLate * FINE_PER_DAY;
            borrowRecord.setFine(fine);
        } else {
            borrowRecord.setFine(0.0);
        }
        return borrowRecordRepository.save(borrowRecord);
    }

    public List<BorrowRecord> getUserBorrowedBooks() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ CHANGE THIS LINE: Use the method that only gets non-returned books.
        return borrowRecordRepository.findByUserId(user.getId());
    }
}
