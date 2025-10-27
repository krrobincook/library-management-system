package com.library_management_system.backend.Repository;

import com.library_management_system.backend.Entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    Optional<BorrowRecord> findByUserIdAndBookIdAndIsReturnedFalse(Long userId, Long bookId);

    List<BorrowRecord> findByUserIdAndIsReturnedFalse(Long userId);

    List<BorrowRecord> findByUserId(Long id);

    boolean existsByBookId(Long bookId);

    // ✅ ADDED: This method will delete all records where the book_id matches.
    void deleteAllByBookId(Long bookId);
}