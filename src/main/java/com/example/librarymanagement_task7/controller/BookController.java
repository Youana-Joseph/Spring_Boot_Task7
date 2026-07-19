package com.example.librarymanagement_task7.controller;

import com.example.librarymanagement_task7.config.LibraryProperties;
import com.example.librarymanagement_task7.model.Book;
import com.example.librarymanagement_task7.service.BookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final LibraryProperties libraryProperties;

    public BookController(BookService bookService, LibraryProperties libraryProperties) {
        this.bookService = bookService;
        this.libraryProperties = libraryProperties;
    }

    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/info")
    public String getLibraryInfo() {
        return "Library Name: " + libraryProperties.getName()
                + ", Max Books: " + libraryProperties.getMaxBooks();
    }

    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    @PostMapping
    public Book addBook(@RequestBody Book book) {
        return bookService.addBook(book);
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
    }
}