/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Unit/JPA slice tests for BookSpecifications covering search, filters, wildcard escaping, and pagination.
 */
package edu.adu.lms.catalog;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookSpecificationsTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @BeforeEach
    void setUpFixture() {
        Book cleanCode = bookRepository.save(new Book(
                "9780132350884", "Clean Code", "Agile Craftsmanship",
                List.of("Robert C. Martin", "Dean Wampler"), "Prentice Hall", 2008,
                "Software Engineering", List.of("Software"), 464, null, null, "/works/OL1", false
        ));
        Book domainDriven = bookRepository.save(new Book(
                "9780321125217", "Domain-Driven Design", "Tackling Complexity",
                List.of("Eric Evans"), "Addison-Wesley", 2003,
                "Software Engineering", List.of("Architecture"), 560, null, null, "/works/OL2", false
        ));
        Book refEncyclopedia = bookRepository.save(new Book(
                "9780824722876", "Encyclopedia of Computer Science", "Vol 28",
                List.of("Allen Kent", "James G. Williams"), "CRC Press", 1993,
                "Computer Science", List.of("Reference"), 496, null, null, "/works/OL3", true
        ));
        Book wildcardTitle = bookRepository.save(new Book(
                "9780000000101", "100% Java_Basics", null,
                List.of("Ada Lovelace"), "Tech Press", 2020,
                "Programming", List.of("Java"), 210, null, null, "/works/OL4", false
        ));

        bookCopyRepository.save(new BookCopy("LMS-COPY-T001", cleanCode, BookCopyStatus.AVAILABLE));
        bookCopyRepository.save(new BookCopy("LMS-COPY-T002", domainDriven, BookCopyStatus.LOANED));
        bookCopyRepository.save(new BookCopy("LMS-COPY-T003", refEncyclopedia, BookCopyStatus.AVAILABLE));
        bookCopyRepository.save(new BookCopy("LMS-COPY-T004", wildcardTitle, BookCopyStatus.MAINTENANCE));
    }

    @Test
    @DisplayName("AC-a: Partial case-insensitive search matches title, multi-author without duplicates, and ISBN-13")
    void matchesTitleAuthorAndIsbnWithoutDuplicates() {
        PageRequest pageReq = PageRequest.of(0, 10, Sort.by("title").ascending());

        Page<Book> byTitle = bookRepository.findAll(BookSpecifications.matchesText("clean"), pageReq);
        assertThat(byTitle.getContent()).extracting(Book::getIsbn13).containsExactly("9780132350884");

        Page<Book> bySecondAuthor = bookRepository.findAll(BookSpecifications.matchesText("wampler"), pageReq);
        assertThat(bySecondAuthor.getContent()).extracting(Book::getIsbn13).containsExactly("9780132350884");

        Page<Book> byPartialAuthorMatchesOneRow = bookRepository.findAll(BookSpecifications.matchesText("e"), pageReq);
        assertThat(byPartialAuthorMatchesOneRow.getTotalElements()).isEqualTo(4);
        assertThat(byPartialAuthorMatchesOneRow.getContent()).hasSize(4);

        Page<Book> byIsbn = bookRepository.findAll(BookSpecifications.matchesText("0321125"), pageReq);
        assertThat(byIsbn.getContent()).extracting(Book::getIsbn13).containsExactly("9780321125217");
    }

    @Test
    @DisplayName("AC-a: Wildcard characters % and _ in search query are escaped as literal text")
    void escapesLikeWildcards() {
        PageRequest pageReq = PageRequest.of(0, 10);

        Page<Book> percentMatches = bookRepository.findAll(BookSpecifications.matchesText("100%"), pageReq);
        assertThat(percentMatches.getContent()).extracting(Book::getIsbn13).containsExactly("9780000000101");

        Page<Book> underscoreMatches = bookRepository.findAll(BookSpecifications.matchesText("java_basics"), pageReq);
        assertThat(underscoreMatches.getContent()).extracting(Book::getIsbn13).containsExactly("9780000000101");

        Page<Book> barePercentDoesNotMatchAll = bookRepository.findAll(BookSpecifications.matchesText("%"), pageReq);
        assertThat(barePercentDoesNotMatchAll.getContent()).extracting(Book::getIsbn13).containsExactly("9780000000101");
    }

    @Test
    @DisplayName("AC-a: Category and availability filters combine cleanly with pagination")
    void filtersByCategoryAndAvailability() {
        CatalogSearchCriteria availableSe = CatalogSearchCriteria.of(null, "Software Engineering", "AVAILABLE_ONLY", 0, 10);
        Page<Book> seAvailable = bookRepository.findAll(
                BookSpecifications.fromCriteria(availableSe),
                PageRequest.of(0, 10, Sort.by("title").ascending())
        );
        assertThat(seAvailable.getContent()).extracting(Book::getIsbn13).containsExactly("9780132350884");

        CatalogSearchCriteria refOnly = CatalogSearchCriteria.of(null, null, "REFERENCE_ONLY", 0, 10);
        Page<Book> refs = bookRepository.findAll(
                BookSpecifications.fromCriteria(refOnly),
                PageRequest.of(0, 10)
        );
        assertThat(refs.getContent()).extracting(Book::getIsbn13).containsExactly("9780824722876");
    }

    @Test
    @DisplayName("REV-S1-005: Hyphenated and spaced ISBN-13 queries match normalized ISBN-13 values while short/non-digit queries stay unchanged")
    void revS1005MatchesHyphenatedAndSpacedIsbnQueries() {
        PageRequest pageReq = PageRequest.of(0, 10, Sort.by("title").ascending());

        Page<Book> fullHyphenated = bookRepository.findAll(
                BookSpecifications.matchesText("978-0-8247-2287-6"), pageReq);
        assertThat(fullHyphenated.getContent()).extracting(Book::getIsbn13).containsExactly("9780824722876");

        Page<Book> partialHyphenated = bookRepository.findAll(
                BookSpecifications.matchesText("0-321-125"), pageReq);
        assertThat(partialHyphenated.getContent()).extracting(Book::getIsbn13).containsExactly("9780321125217");

        Page<Book> spacedIsbn = bookRepository.findAll(
                BookSpecifications.matchesText("978 0 1323 5088 4"), pageReq);
        assertThat(spacedIsbn.getContent()).extracting(Book::getIsbn13).containsExactly("9780132350884");

        Page<Book> tooShortDigits = bookRepository.findAll(
                BookSpecifications.matchesText("97-8"), pageReq);
        assertThat(tooShortDigits.getContent()).isEmpty();

        Page<Book> hyphenatedTitle = bookRepository.findAll(
                BookSpecifications.matchesText("Domain-Driven"), pageReq);
        assertThat(hyphenatedTitle.getContent()).extracting(Book::getIsbn13).containsExactly("9780321125217");
    }
}
