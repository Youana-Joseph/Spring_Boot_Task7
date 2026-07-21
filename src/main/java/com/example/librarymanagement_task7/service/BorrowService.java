package com.example.librarymanagement_task7.service;

import com.example.librarymanagement_task7.model.BorrowRecord;
import org.springframework.stereotype.Service;
import com.example.librarymanagement_task7.model.Book;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class BorrowService {

    private final List<BorrowRecord> borrowRecords = new ArrayList<>();
    private final BookService bookService;

    public BorrowService(BookService bookService) {
        this.bookService = bookService;
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecords;
    }
    public BorrowRecord borrowBook(Long bookId, String userId) {

        Book book = bookService.getBookById(bookId);

        if (!book.getAvailable()) {
            throw new RuntimeException("Book is already borrowed.");
        }
        if (countActiveBorrowedBooks(userId) >= 5) {
            throw new RuntimeException("User cannot borrow more than 5 books.");
        }

        BorrowRecord record = new BorrowRecord();

        record.setBorrowId((long) (borrowRecords.size() + 1));
        record.setBookId(bookId);
        record.setUserId(userId);
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(14));
        record.setStatus("Borrowed");

        borrowRecords.add(record);

        book.setAvailable(false);

        return record;
    }
    private long countActiveBorrowedBooks(String userId) {
        return borrowRecords.stream()
                .filter(record -> record.getUserId().equals(userId))
                .filter(record -> "Borrowed".equals(record.getStatus()))
                .count();
    }
    public BorrowRecord returnBook(Long bookId) {

        for (BorrowRecord record : borrowRecords) {

            if (record.getBookId().equals(bookId)
                    && "Borrowed".equals(record.getStatus())) {

                Book book = bookService.getBookById(bookId);

                record.setReturnDate(LocalDate.now());
                record.setStatus("Returned");

                book.setAvailable(true);

                return record;
            }
        }

        throw new RuntimeException("No active borrow record found for this book.");
    }
}