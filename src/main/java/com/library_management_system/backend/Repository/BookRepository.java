package com.library_management_system.backend.Repository;

import com.library_management_system.backend.Entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    // Find all available books
    List<Book> findByIsAvailableTrue();
    // Find a book by its title
    List<Book> findByTitleContainingIgnoreCase(String title);
}
