package com.SemProject.library_management_system.Repository;

import com.SemProject.library_management_system.Entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
}
