package com.example.librarymanagement_task7.service;

import com.example.librarymanagement_task7.model.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.example.librarymanagement_task7.exception.BookNotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookServiceTest {

    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookService = new BookService();
    }

    @Test
    void testGetAllBooks() {
        List<Book> books = bookService.getAllBooks();

        assertNotNull(books);
        assertEquals(3, books.size());
    }

    @Test
    void testGetBookById() {
        Book book = bookService.getBookById(1L);

        assertNotNull(book);
        assertEquals("Clean Code", book.getTitle());
    }

    @Test
    void testAddBook() {
        Book newBook = new Book(
                4L,
                "Java Programming",
                "John Smith",
                "Programming",true
        );

        bookService.addBook(newBook);

        assertEquals(4, bookService.getAllBooks().size());

        assertEquals(
                "Java Programming",
                bookService.getBookById(4L).getTitle()
        );
    }

    @Test
    void testDeleteBook() {
        bookService.deleteBook(1L);

        assertThrows(BookNotFoundException.class, () -> {
            bookService.getBookById(1L);
        });
    }
}