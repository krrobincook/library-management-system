package com.SemProject.library_management_system.Controller;

import com.SemProject.library_management_system.Entity.BorrowRecord;
import com.SemProject.library_management_system.Service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/issuerecords")
public class borrowRecordController {
    @Autowired
    private BorrowRecordService borrowRecordService;
    @PostMapping("/borrowTheBook/{bookId}")
    public ResponseEntity<BorrowRecord> borrowTheBook(@PathVariable Long bookId){
        return ResponseEntity.ok(borrowRecordService.borrowTheBook(bookId));
    }

    @PostMapping("/returnTheBook/{borrowRecordId}")
    public ResponseEntity<BorrowRecord> returnTheBook(@PathVariable Long borrowRecordId){
        return ResponseEntity.ok(borrowRecordService.returnTheBook(borrowRecordId));
    }
}
