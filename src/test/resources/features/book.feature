Feature: Library Book Management

  Scenario: Add a new book
    Given the library is running
    When I add a book with id 10, title "Spring Boot", author "Craig Walls", and category "Programming"
    Then the book should be added successfully

  Scenario: Get a book by id
    Given a book with id 1 exists
    When I search for book with id 1
    Then the book title should be "Clean Code"

  Scenario: Update a book
    Given a book with id 1 exists
    When I update the title to "Clean Code Second Edition"
    Then the book title should be "Clean Code Second Edition"

  Scenario: Delete a book
    Given a book with id 2 exists
    When I delete the book
    Then the book should no longer exist

  Scenario: Borrow an available book
    Given book 1 is available
    When user "Ahmed" borrows book 1
    Then the book should become unavailable

  Scenario: Return a borrowed book
    Given user "Ahmed" borrowed book 1
    When the user returns book 1
    Then the book should become available

  Scenario: Borrow unavailable book
    Given book 1 is already borrowed
    When user "Ali" borrows book 1
    Then borrowing should fail

  Scenario: User reaches borrow limit
    Given user "Ahmed" already borrowed 5 books
    When the user borrows another book
    Then borrowing should fail

  Scenario: User has 3 overdue books
    Given user "Ahmed" has 3 overdue books
    When the user borrows another book
    Then borrowing should be blocked

  Scenario: Delete borrowed book
    Given book 1 is borrowed
    When I delete book 1
    Then deletion should fail

  Scenario: Borrow record becomes overdue
    Given a borrowed book is past its due date
    When overdue status is checked
    Then the borrow record should be marked as "OVERDUE"