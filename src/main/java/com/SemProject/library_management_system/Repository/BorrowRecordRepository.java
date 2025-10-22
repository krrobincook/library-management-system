package com.SemProject.library_management_system.Repository;

import com.SemProject.library_management_system.Entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    Optional<BorrowRecord> findByUserIdAndBookIdAndIsReturnedFalse(Long userId, Long bookId);
}
