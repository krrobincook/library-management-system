package com.library_management_system.backend.Controller;

import com.library_management_system.backend.Entity.BorrowRecord;
import com.library_management_system.backend.Entity.User;
import com.library_management_system.backend.Repository.UserRepository;
import com.library_management_system.backend.Service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/issuerecords")
public class borrowRecordController {
    @Autowired
    private BorrowRecordService borrowRecordService;
    @Autowired
    private UserRepository userRepository;
    @PostMapping("/borrowTheBook/{bookId}")
    public ResponseEntity<BorrowRecord> borrowTheBook(@PathVariable Long bookId){
        return ResponseEntity.ok(borrowRecordService.borrowTheBook(bookId));
    }

    @PostMapping("/returnTheBook/{borrowRecordId}")
    public ResponseEntity<BorrowRecord> returnTheBook(@PathVariable Long borrowRecordId){
        return ResponseEntity.ok(borrowRecordService.returnTheBook(borrowRecordId));
    }

    @GetMapping("/userborrowed")
    public ResponseEntity<List<BorrowRecord>> getUserBorrowedBooks() {
        return ResponseEntity.ok(borrowRecordService.getUserBorrowedBooks());
    }
}
