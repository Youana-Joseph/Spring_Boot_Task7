package com.example.librarymanagement_task7.steps;

import com.example.librarymanagement_task7.model.Book;
import com.example.librarymanagement_task7.model.BorrowRecord;
import com.example.librarymanagement_task7.service.BookService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

public class BookSteps {

    @Autowired
    private BookService bookService;

    private Book addedBook;
    private Book foundBook;
    private Exception exception;
    private String userId;
    private Long currentBookId;

    @Given("the library is running")
    public void the_library_is_running() {
        Assertions.assertNotNull(bookService);
    }


    @When("I add a book with id {long}, title {string}, author {string}, and category {string}")
    public void i_add_a_book(Long id,
                             String title,
                             String author,
                             String category) {

        Book book = new Book(id, title, author, category, true);

        addedBook = bookService.addBook(book);
    }

    @Then("the book should be added successfully")
    public void the_book_should_be_added_successfully() {

        Assertions.assertNotNull(addedBook);

        Assertions.assertTrue(
                bookService.getAllBooks()
                        .stream()
                        .anyMatch(b -> b.getId().equals(addedBook.getId()))
        );
    }


    @Given("a book with id {long} exists")
    public void a_book_with_id_exists(Long id) {

        currentBookId = id;

        foundBook = bookService.getBookById(id);

        Assertions.assertNotNull(foundBook);
    }

    @When("I search for book with id {long}")
    public void i_search_for_book(Long id) {

        foundBook = bookService.getBookById(id);
    }

    @Then("the book title should be {string}")
    public void the_book_title_should_be(String title) {

        Assertions.assertEquals(title, foundBook.getTitle());
    }


    @When("I update the title to {string}")
    public void i_update_the_title(String title) {

        Book updated = new Book(
                currentBookId,
                title,
                foundBook.getAuthor(),
                foundBook.getCategory(),
                foundBook.getAvailable()
        );

        foundBook = bookService.updateBook(currentBookId, updated);
    }


    @When("I delete the book")
    public void i_delete_the_book() {

        bookService.deleteBook(currentBookId);
    }

    @Then("the book should no longer exist")
    public void the_book_should_no_longer_exist() {

        Assertions.assertThrows(
                RuntimeException.class,
                () -> bookService.getBookById(currentBookId)
        );
    }

    @Given("book {long} is available")
    public void book_is_available(Long id) {

        currentBookId = id;

        Book book = bookService.getBookById(id);
        book.setAvailable(true);
    }

    @When("user {string} borrows book {long}")
    public void user_borrows_book(String user, Long id) {

        try {
            foundBook = bookService.borrowBook(id, user);
        } catch (Exception ex) {
            exception = ex;
        }
    }

    @Then("the book should become unavailable")
    public void the_book_should_become_unavailable() {

        Assertions.assertFalse(
                bookService.getBookById(currentBookId).getAvailable()
        );
    }


    @Given("user {string} borrowed book {long}")
    public void user_borrowed_book(String user, Long id) {

        Book book = bookService.getBookById(id);

        if (book.getAvailable()) {
            bookService.borrowBook(id, user);
        }

        currentBookId = id;
    }

    @When("the user returns book {long}")
    public void the_user_returns_book(Long id) {

        foundBook = bookService.returnBook(id);
    }

    @Then("the book should become available")
    public void the_book_should_become_available() {

        Assertions.assertTrue(
                bookService.getBookById(currentBookId).getAvailable()
        );
    }


    @Given("book {long} is already borrowed")
    public void book_is_already_borrowed(Long id) {

        Book book = bookService.getBookById(id);

        if (book.getAvailable()) {
            bookService.borrowBook(id, "Someone");
        }

        currentBookId = id;
    }

    @Then("borrowing should fail")
    public void borrowing_should_fail() {

        Assertions.assertNotNull(exception);
    }


    @Given("user {string} already borrowed 5 books")
    public void user_already_borrowed_five_books(String user) {

        for (int i = 0; i < 5; i++) {

            bookService.addBorrowRecord(
                    new BorrowRecord(
                            100L + i,
                            1000L + i,
                            user,
                            LocalDate.now(),
                            LocalDate.now().plusDays(14),
                            null,
                            "BORROWED"
                    )
            );
        }

        userId = user;
    }

    @When("the user borrows another book")
    public void the_user_borrows_another_book() {

        try {
            bookService.borrowBook(3L, userId);
        } catch (Exception ex) {
            exception = ex;
        }
    }


    @Given("user {string} has 3 overdue books")
    public void user_has_three_overdue_books(String user) {

        for (int i = 0; i < 3; i++) {

            bookService.addBorrowRecord(
                    new BorrowRecord(
                            200L + i,
                            2000L + i,
                            user,
                            LocalDate.now().minusDays(20),
                            LocalDate.now().minusDays(5),
                            null,
                            "BORROWED"
                    )
            );
        }

        bookService.updateOverdueStatus();

        userId = user;
    }

    @Then("borrowing should be blocked")
    public void borrowing_should_be_blocked() {

        Assertions.assertNotNull(exception);
    }


    @Given("book {long} is borrowed")
    public void book_is_borrowed(Long id) {

        Book book = bookService.getBookById(id);

        if (book.getAvailable()) {
            bookService.borrowBook(id, "Ahmed");
        }

        currentBookId = id;
    }

    @When("I delete book {long}")
    public void i_delete_book(Long id) {

        try {
            bookService.deleteBook(id);
        } catch (Exception ex) {
            exception = ex;
        }
    }

    @Then("deletion should fail")
    public void deletion_should_fail() {

        Assertions.assertNotNull(exception);
    }


    @Given("a borrowed book is past its due date")
    public void a_borrowed_book_is_past_its_due_date() {

        bookService.addBorrowRecord(
                new BorrowRecord(
                        999L,
                        999L,
                        "Ahmed",
                        LocalDate.now().minusDays(30),
                        LocalDate.now().minusDays(15),
                        null,
                        "BORROWED"
                )
        );
    }

    @When("overdue status is checked")
    public void overdue_status_is_checked() {

        bookService.updateOverdueStatus();
    }

    @Then("the borrow record should be marked as {string}")
    public void the_borrow_record_should_be_marked_as(String status) {

        BorrowRecord record =
                bookService.getBorrowRecords()
                        .get(bookService.getBorrowRecords().size() - 1);

        Assertions.assertEquals(status, record.getStatus());
    }
}