/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for CatalogService search, detail, and stats (LMS-004).
 */
package edu.adu.lms.unit;

import edu.adu.lms.catalog.BookDetail;
import edu.adu.lms.catalog.BookNotFoundException;
import edu.adu.lms.catalog.CatalogSearchCriteria;
import edu.adu.lms.catalog.CatalogService;
import edu.adu.lms.catalog.CatalogStats;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogServiceUnitTest {

    @Mock private BookRepository bookRepository;
    @Mock private BookCopyRepository bookCopyRepository;

    @InjectMocks private CatalogService service;

    @Test
    @DisplayName("search returns empty page when repository finds no matches")
    @SuppressWarnings("unchecked")
    void searchEmptyPage() {
        when(bookRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(Page.empty());
        assertThat(service.search(null)).isEmpty();
    }

    @Test
    @DisplayName("search maps Book entities and batched authors/copy counts cleanly")
    @SuppressWarnings("unchecked")
    void searchMapsBatchedResults() {
        Book b = new Book("9780132350884", "Clean Code", null, List.of("Robert C. Martin"), "P", 2008, "CS", List.of("SE"), 464, null, null, null, false);
        when(bookRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(b)));
        when(bookRepository.findAllByIdInWithAuthors(any())).thenReturn(List.of(b));
        when(bookCopyRepository.countCopiesByBookIdsAndStatus(any())).thenReturn(List.of());

        var page = service.search(CatalogSearchCriteria.of("Clean", null, null, 0, 20));
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).title()).isEqualTo("Clean Code");
    }

    @Test
    @DisplayName("getDetail returns copy counts and rejects blank/missing ISBN")
    void getDetailWorksAndRejectsMissing() {
        assertThatThrownBy(() -> service.getDetail(" ")).isInstanceOf(BookNotFoundException.class);
        when(bookRepository.findByIsbn13("999")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getDetail("999")).isInstanceOf(BookNotFoundException.class);

        Book b = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of("SE"), 464, null, null, null, false);
        BookCopy c1 = new BookCopy("LMS-COPY-1001", b, BookCopyStatus.AVAILABLE);
        BookCopy c2 = new BookCopy("LMS-COPY-1002", b, BookCopyStatus.LOANED);
        when(bookRepository.findByIsbn13("9780132350884")).thenReturn(Optional.of(b));
        when(bookCopyRepository.findByBookIsbn13OrderByBarcodeAsc("9780132350884")).thenReturn(List.of(c1, c2));

        BookDetail detail = service.getDetail("9780132350884");
        assertThat(detail.totalCopies()).isEqualTo(2);
        assertThat(detail.availableCopies()).isEqualTo(1);
    }

    @Test
    @DisplayName("getCatalogStats aggregates repository counts accurately")
    void getStatsWorks() {
        when(bookRepository.count()).thenReturn(782L);
        when(bookCopyRepository.count()).thenReturn(1706L);
        when(bookRepository.findDistinctCategories()).thenReturn(List.of("CS", "Math"));
        when(bookRepository.countByReferenceOnlyTrue()).thenReturn(3L);
        CatalogStats stats = service.getCatalogStats();
        assertThat(stats.totalBooks()).isEqualTo(782L);
        assertThat(stats.totalCopies()).isEqualTo(1706L);
        assertThat(stats.categoryCount()).isEqualTo(2L);
        assertThat(stats.referenceOnlyCount()).isEqualTo(3L);
    }
}
