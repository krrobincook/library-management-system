package com.SemProject.library_management_system.Repository;

import com.SemProject.library_management_system.Entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    // Find all available books
    List<Book> findByIsAvailableTrue();

    // Find a book by its title
    Book findByTitle(String title);
}
