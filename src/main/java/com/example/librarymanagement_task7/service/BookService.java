package com.example.librarymanagement_task7.service;

import com.example.librarymanagement_task7.model.Book;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookService {
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    private List<Book> books = new ArrayList<>();
    public BookService() {
        books.add(new Book(1L, "Clean Code", "Robert C. Martin", "Programming"));
        books.add(new Book(2L, "Harry Potter", "JK Rowling", "Fantasy"));
        books.add(new Book(3L, "Atomic Habits", "James Clear", "Self Development"));
    }
    public List<Book> getAllBooks() {
        logger.info("Fetching all books");
        return books;
    }

    public Book getBookById(Long id) {
        logger.info("Searching for book with ID {}", id);

        for (Book book : books) {
            if (book.getId().equals(id)) {
                return book;
            }
        }

        logger.warn("Book with ID {} not found", id);
        return null;
    }

    public Book addBook(Book book) {
        logger.info("Adding book: {}", book.getTitle());
        books.add(book);
        return book;
    }

    public void deleteBook(Long id) {
        logger.info("Deleting book with ID {}", id);
        books.removeIf(book -> book.getId().equals(id));
    }
}