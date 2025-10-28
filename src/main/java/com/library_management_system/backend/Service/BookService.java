package com.library_management_system.backend.Service;

import com.library_management_system.backend.DTO.BookDTO;
import com.library_management_system.backend.Entity.Book;
import com.library_management_system.backend.Repository.BookRepository;
import com.library_management_system.backend.Repository.BorrowRecordRepository; // ✅ 1. Import repository
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // ✅ 2. Import Transactional

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService {
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository; // ✅ 3. Inject the repository

    // ... (getAllBooks, getBookById, addBook, updateBook methods are unchanged) ...
    private BookDTO convertToDto(Book book) {
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setIsbn(book.getIsbn());
        dto.setQuantity(book.getQuantity());
        dto.setDescription(book.getDescription());
        dto.setIsAvailable(book.getIsAvailable());
        return dto;
    }

    public List<BookDTO> getAllBooks(){
        return bookRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Book getBookById(Long id){
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
    }

    public Book addBook(BookDTO bookDTO){
        Book book = new Book();
        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        book.setIsbn(bookDTO.getIsbn());
        book.setDescription(bookDTO.getDescription());
        book.setIsAvailable(bookDTO.getIsAvailable());
        book.setQuantity(bookDTO.getQuantity());
        return bookRepository.save(book);
    }

    public Book updateBook(Long id, BookDTO bookDTO){
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        book.setIsbn(bookDTO.getIsbn());
        book.setIsAvailable(bookDTO.getIsAvailable());
        book.setDescription(bookDTO.getDescription());
        book.setQuantity(bookDTO.getQuantity());
        return bookRepository.save(book);
    }

    public List<Book> searchBookByTitle(String title){
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    // ✅ 4. Add @Transactional and update the delete logic
    @Transactional
    public void deleteBookById(Long id) {
        // Step 1: Delete all borrow records associated with this book ID.
        borrowRecordRepository.deleteAllByBookId(id);

        // Step 2: Delete the book itself.
        bookRepository.deleteById(id);
    }
}