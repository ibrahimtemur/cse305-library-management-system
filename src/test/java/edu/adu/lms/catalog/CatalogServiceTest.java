/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Service layer TDD tests for CatalogService covering projections, copy status breakdowns, 404, and empty results.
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
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(CatalogService.class)
class CatalogServiceTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private CatalogService catalogService;

    @BeforeEach
    void setUpFixture() {
        Book algorithms = bookRepository.save(new Book(
                "9780262046305", "Introduction to Algorithms", "Fourth Edition",
                List.of("Thomas H. Cormen", "Charles E. Leiserson"), "MIT Press", 2022,
                "Computer Science", List.of("Algorithms", "Data Structures"), 1312, null, null, "/works/OL10", false
        ));
        Book reference = bookRepository.save(new Book(
                "9780824722876", "Encyclopedia of Computer Science and Technology", "Vol. 28",
                List.of("Allen Kent"), "Marcel Dekker", 1993,
                "Computer Science", List.of("Encyclopedias"), 496, null, null, "/works/OL11", true
        ));

        bookCopyRepository.save(new BookCopy("LMS-COPY-9005", algorithms, BookCopyStatus.LOST));
        bookCopyRepository.save(new BookCopy("LMS-COPY-9001", algorithms, BookCopyStatus.AVAILABLE));
        bookCopyRepository.save(new BookCopy("LMS-COPY-9003", algorithms, BookCopyStatus.RESERVED));
        bookCopyRepository.save(new BookCopy("LMS-COPY-9002", algorithms, BookCopyStatus.LOANED));
        bookCopyRepository.save(new BookCopy("LMS-COPY-9004", algorithms, BookCopyStatus.MAINTENANCE));
        bookCopyRepository.save(new BookCopy("LMS-COPY-9101", reference, BookCopyStatus.AVAILABLE));
    }

    @Test
    @DisplayName("AC-a/AC-c: Search returns BookSummary projections with eager authors and copy counts")
    void searchReturnsSummariesWithCopyCountsAndReferenceFlag() {
        Page<BookSummary> result = catalogService.search(
                CatalogSearchCriteria.of("cormen", "Computer Science", "ALL", 0, 10)
        );

        assertThat(result.getTotalElements()).isEqualTo(1);
        BookSummary summary = result.getContent().get(0);
        assertThat(summary.isbn13()).isEqualTo("9780262046305");
        assertThat(summary.authors()).containsExactly("Thomas H. Cormen", "Charles E. Leiserson");
        assertThat(summary.totalCopies()).isEqualTo(5);
        assertThat(summary.availableCopies()).isEqualTo(1);
        assertThat(summary.referenceOnly()).isFalse();

        Page<BookSummary> refResult = catalogService.search(
                CatalogSearchCriteria.of(null, null, "REFERENCE_ONLY", 0, 10)
        );
        assertThat(refResult.getTotalElements()).isEqualTo(1);
        assertThat(refResult.getContent().get(0).referenceOnly()).isTrue();
    }

    @Test
    @DisplayName("AC-b: getDetail returns all bibliographic fields, ordered copies, and all 5 status counts")
    void getDetailReturnsFullFieldsAndFiveStatuses() {
        BookDetail detail = catalogService.getDetail("9780262046305");

        assertThat(detail.title()).isEqualTo("Introduction to Algorithms");
        assertThat(detail.subtitle()).isEqualTo("Fourth Edition");
        assertThat(detail.publisher()).isEqualTo("MIT Press");
        assertThat(detail.firstPublishYear()).isEqualTo(2022);
        assertThat(detail.pageCount()).isEqualTo(1312);
        assertThat(detail.subjects()).containsExactly("Algorithms", "Data Structures");
        assertThat(detail.copies()).extracting(BookDetail.CopyItem::barcode)
                .containsExactly("LMS-COPY-9001", "LMS-COPY-9002", "LMS-COPY-9003", "LMS-COPY-9004", "LMS-COPY-9005");
        assertThat(detail.copies()).extracting(BookDetail.CopyItem::status)
                .containsExactly(
                        BookCopyStatus.AVAILABLE,
                        BookCopyStatus.LOANED,
                        BookCopyStatus.RESERVED,
                        BookCopyStatus.MAINTENANCE,
                        BookCopyStatus.LOST
                );
        assertThat(detail.statusCounts()).containsEntry(BookCopyStatus.AVAILABLE, 1L)
                .containsEntry(BookCopyStatus.LOANED, 1L)
                .containsEntry(BookCopyStatus.RESERVED, 1L)
                .containsEntry(BookCopyStatus.MAINTENANCE, 1L)
                .containsEntry(BookCopyStatus.LOST, 1L);
    }

    @Test
    @DisplayName("AC-d & 404: Non-matching search returns empty page; unknown ISBN throws BookNotFoundException")
    void emptySearchAndUnknownIsbn() {
        Page<BookSummary> empty = catalogService.search(CatalogSearchCriteria.of("nonexistent-xyz", null, null, 0, 10));
        assertThat(empty.isEmpty()).isTrue();
        assertThat(empty.getTotalElements()).isZero();

        assertThatThrownBy(() -> catalogService.getDetail("9999999999999"))
                .isInstanceOf(BookNotFoundException.class);
        assertThatThrownBy(() -> catalogService.getDetail("  "))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    @DisplayName("Catalog stats and category listing reflect repository totals")
    void statsAndCategoriesMatchFixture() {
        assertThat(catalogService.listCategories()).containsExactly("Computer Science");
        CatalogStats stats = catalogService.getCatalogStats();
        assertThat(stats.totalBooks()).isEqualTo(2);
        assertThat(stats.totalCopies()).isEqualTo(6);
        assertThat(stats.categoryCount()).isEqualTo(1);
        assertThat(stats.referenceOnlyCount()).isEqualTo(1);
    }
}
