package bookstoread;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.util.*;

import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.*;

public class BookShelfSpec {

    private Book effectiveJava;
    private Book codeComplete;
    private Book mythicalManMonth;

    private BookShelf shelf;

    @BeforeEach
    void setUp() {
        effectiveJava = new Book("Effective Java", "Joshua Bloch",
                LocalDate.of(2008, Month.MAY, 8));
        codeComplete = new Book("Code Complete", "Steve McConnel",
                LocalDate.of(2004, Month.JUNE, 9));
        mythicalManMonth = new Book("The Mythical Man-Month",
                "Frederick Phillips Brooks",
                LocalDate.of(1975, Month.JANUARY, 1));
        shelf = new BookShelf();
    }

    @Test
    public void shelfEmptyWhenNoBookAdded() {
        List<Book> books = shelf.books();
        assertTrue(books.isEmpty(), () -> "BookShelf should be empty.");
    }

    @Test
    void bookshelfContainsTwoBooksWhenTwoBooksAdded() {
        shelf.add(effectiveJava, codeComplete);
        List<Book> books = shelf.books();
        assertEquals(2, books.size(), () -> "BookShelf should have two books.");
    }

    @Test
    public void emptyBookShelfWhenAddIsCalledWithoutBooks() {
        shelf.add(); // Aucun argument
        List<Book> books = shelf.books();
        assertTrue(books.isEmpty(), () -> "BookShelf should be empty.");
    }

    @Test
    void booksReturnedFromBookShelfIsImmutableForClient() {
        shelf.add(effectiveJava, codeComplete);
        List<Book> books = shelf.books();
        try {
            books.add(mythicalManMonth);
            fail("Should not be able to add book to books");
        } catch (Exception e) {
            assertInstanceOf(UnsupportedOperationException.class, e, () -> "Should throw UnsupportedOperationException.");
        }
    }

    @Test
    void bookshelfArrangedByBookTitle() {
        shelf.add(effectiveJava, codeComplete, mythicalManMonth);
        List<Book> arrangedBooks = shelf.arrange();
        List<Book> expectedOrder = asList(codeComplete, effectiveJava, mythicalManMonth);
        assertEquals(expectedOrder, arrangedBooks, () -> "Books should be arranged lexicographically by title");
    }

    @Test
    void booksInBookShelfAreInInsertionOrderAfterCallingArrange() {
        shelf.add(effectiveJava, codeComplete, mythicalManMonth);
        shelf.arrange();
        List<Book> books = shelf.books();
        List<Book> expectedInsertionOrder = asList(effectiveJava, codeComplete, mythicalManMonth);
        assertEquals(expectedInsertionOrder, books, () -> "Books in bookshelf are in insertion order");
    }

    @Test
    void bookshelfArrangedByUserProvidedCriteria() {
        shelf.add(effectiveJava, codeComplete, mythicalManMonth);
        List<Book> books = shelf.arrange(Comparator.<Book>naturalOrder().reversed());
        assertEquals(asList(mythicalManMonth, effectiveJava, codeComplete), books, () -> "Books in a bookshelf are arranged in descending order of book title");
    }

    @Test
    void bookshelfArrangedByPublicationDate() {
        shelf.add(effectiveJava, codeComplete, mythicalManMonth);

        List<Book> arrangedBooks = shelf.arrangeByPublicationDate();

        List<Book> expectedOrder = asList(mythicalManMonth, codeComplete, effectiveJava);

        assertEquals(expectedOrder, arrangedBooks,
                () -> "Books should be arranged chronologically by publication date");
    }

    @Test
    @DisplayName("books inside bookshelf are grouped by publication year")
    void groupBooksInsideBookShelfByPublicationYear() {
        Book cleanCode = new Book("Clean Code", "Robert C. Martin",
                LocalDate.of(2008, Month.MAY, 1)); // Ajout d'un livre pour l'exemple

        shelf.add(effectiveJava, codeComplete, mythicalManMonth, cleanCode);

        Map<Year, List<Book>> booksByPublicationYear = shelf.groupByPublicationYear();
        assertTrue(booksByPublicationYear.containsKey(Year.of(2008)), "Should contain 2008");
        assertTrue(booksByPublicationYear.containsKey(Year.of(2004)), "Should contain 2004");
        assertTrue(booksByPublicationYear.containsKey(Year.of(1975)), "Should contain 1975");

        List<Book> books2008 = booksByPublicationYear.get(Year.of(2008));
        assertTrue(books2008.contains(effectiveJava), "2008 list contains effectiveJava");
        assertTrue(books2008.contains(cleanCode), "2008 list contains cleanCode");

        List<Book> books2004 = booksByPublicationYear.get(Year.of(2004));
        assertEquals(1, books2004.size());
        assertTrue(books2004.contains(codeComplete));
    }

}