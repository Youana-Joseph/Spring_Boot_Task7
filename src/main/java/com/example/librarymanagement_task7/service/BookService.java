package com.example.librarymanagement_task7.service;

import com.example.librarymanagement_task7.exception.BookNotFoundException;
import com.example.librarymanagement_task7.exception.BorrowLimitExceededException;
import com.example.librarymanagement_task7.exception.BookBorrowedException;
import com.example.librarymanagement_task7.model.Book;
import com.example.librarymanagement_task7.model.BorrowRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    private List<Book> books = new ArrayList<>();
    private List<BorrowRecord> borrowRecords = new ArrayList<>();

    public BookService() {

        books.add(new Book(1L, "Clean Code", "Robert C. Martin", "Programming", true));
        books.add(new Book(2L, "Harry Potter", "JK Rowling", "Fantasy", true));
        books.add(new Book(3L, "Atomic Habits", "James Clear", "Self Development", true));

        borrowRecords.add(new BorrowRecord(
                1L,
                100L,
                "user1",
                LocalDate.now().minusDays(25),
                LocalDate.now().minusDays(11),
                null,
                "BORROWED"
        ));

        borrowRecords.add(new BorrowRecord(
                2L,
                101L,
                "user1",
                LocalDate.now().minusDays(24),
                LocalDate.now().minusDays(10),
                null,
                "BORROWED"
        ));

        borrowRecords.add(new BorrowRecord(
                3L,
                102L,
                "user1",
                LocalDate.now().minusDays(23),
                LocalDate.now().minusDays(9),
                null,
                "BORROWED"
        ));
    }

    public List<Book> getAllBooks() {
        logger.info("Fetching all books");
        return books;
    }

    public Book getBookById(Long id) {

        logger.info("Searching for book with ID {}", id);

        return books.stream()
                .filter(book -> book.getId().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new BookNotFoundException("Book with ID " + id + " not found"));
    }

    public Book addBook(Book book) {

        book.setAvailable(true);

        logger.info("Adding book: {}", book.getTitle());

        books.add(book);

        return book;
    }

    public void deleteBook(Long id) {

        Book book = getBookById(id);

        if (!book.getAvailable()) {
            throw new BookBorrowedException(
                    "Cannot delete a book that is currently borrowed."
            );
        }

        logger.info("Deleting book with ID {}", id);

        books.removeIf(b -> b.getId().equals(id));
    }

    public Book borrowBook(Long id, String userId) {
        updateOverdueBooks();
        Book book = getBookById(id);

        if (!book.getAvailable()) {
            throw new RuntimeException("Book is already borrowed.");
        }

        if (getActiveBorrowCount(userId) >= 5) {
            throw new BorrowLimitExceededException(
                    "User cannot borrow more than 5 books."
            );
        }

        long overdueBooks = borrowRecords.stream()
                .filter(record -> record.getUserId().equals(userId))
                .filter(record -> "OVERDUE".equals(record.getStatus()))
                .count();

        if (overdueBooks >= 3) {
            throw new BorrowLimitExceededException(
                    "Borrowing blocked. User has 3 or more overdue books."
            );
        }

        book.setAvailable(false);

        BorrowRecord record = new BorrowRecord(
                (long) (borrowRecords.size() + 1),
                id,
                userId,
                LocalDate.now(),
                LocalDate.now().plusDays(14),
                null,
                "BORROWED"
        );

        borrowRecords.add(record);

        logger.info("Book {} borrowed by {}", book.getTitle(), userId);

        return book;
    }
    public Book returnBook(Long id) {
        updateOverdueBooks();
        Book book = getBookById(id);

        book.setAvailable(true);

        for (BorrowRecord record : borrowRecords) {

            if (record.getBookId().equals(id)
                    && record.getReturnDate() == null) {

                record.setReturnDate(LocalDate.now());
                record.setStatus("RETURNED");
                break;
            }
        }

        logger.info("Book {} returned", book.getTitle());

        return book;
    }
    public Book updateBook(Long id, Book updatedBook) {

        Book existingBook = getBookById(id);

        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(updatedBook.getAuthor());
        existingBook.setCategory(updatedBook.getCategory());

        return existingBook;
    }
    private long getActiveBorrowCount(String userId) {
        return borrowRecords.stream()
                .filter(record -> record.getUserId().equals(userId))
                .filter(record -> "BORROWED".equals(record.getStatus()))
                .count();
    }
    private void updateOverdueBooks() {

        for (BorrowRecord record : borrowRecords) {

            if (record.getReturnDate() == null &&
                    record.getDueDate().isBefore(LocalDate.now())) {

                record.setStatus("OVERDUE");
            }
        }
    }
    public void addBorrowRecord(BorrowRecord record) {
        borrowRecords.add(record);
    }
    public List<BorrowRecord> getBorrowRecords() {
        return borrowRecords;
    }

    public void updateOverdueStatus() {
        updateOverdueBooks();
    }
    public void clearBorrowRecords() {
        borrowRecords.clear();
    }
    public void clearBooks() {
        books.clear();
    }
    public void addBookToLibrary(Book book) {
        books.add(book);
    }
}