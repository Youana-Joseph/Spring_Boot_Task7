package com.example.librarymanagement_task7.controller;

import com.example.librarymanagement_task7.model.BorrowRecord;
import com.example.librarymanagement_task7.service.BorrowService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/borrow")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @GetMapping
    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowService.getAllBorrowRecords();
    }
    @PostMapping("/{bookId}")
    public BorrowRecord borrowBook(@PathVariable Long bookId,
                                   @RequestParam String userId) {
        return borrowService.borrowBook(bookId, userId);
    }
    @PostMapping("/return/{bookId}")
    public BorrowRecord returnBook(@PathVariable Long bookId) {
        return borrowService.returnBook(bookId);
    }
}