/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Read-only catalog search, filtering, pagination, and book detail service (LMS-004).
 */
package edu.adu.lms.catalog;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;

    public CatalogService(BookRepository bookRepository, BookCopyRepository bookCopyRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    public Page<BookSummary> search(CatalogSearchCriteria criteria) {
        CatalogSearchCriteria effective = criteria == null
                ? CatalogSearchCriteria.of(null, null, null, 0, CatalogSearchCriteria.DEFAULT_PAGE_SIZE)
                : criteria;
        Pageable pageable = PageRequest.of(
                effective.page(),
                effective.size(),
                Sort.by(Sort.Order.asc("title"), Sort.Order.asc("isbn13"))
        );

        Page<Book> page = bookRepository.findAll(BookSpecifications.fromCriteria(effective), pageable);
        if (page.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, page.getTotalElements());
        }

        List<Long> bookIds = page.getContent().stream().map(Book::getId).toList();
        Map<Long, List<String>> authorsByBookId = loadAuthorsByBookId(bookIds);
        Map<Long, EnumMap<BookCopyStatus, Long>> copyCountsByBookId = loadCopyCountsByBookId(bookIds);

        List<BookSummary> summaries = page.getContent().stream()
                .map(book -> toSummary(book, authorsByBookId, copyCountsByBookId))
                .toList();

        return new PageImpl<>(summaries, pageable, page.getTotalElements());
    }

    public BookDetail getDetail(String isbn13) {
        if (isbn13 == null || isbn13.isBlank()) {
            throw new BookNotFoundException(String.valueOf(isbn13));
        }
        String trimmed = isbn13.trim();
        Book book = bookRepository.findByIsbn13(trimmed)
                .orElseThrow(() -> new BookNotFoundException(trimmed));

        List<String> authors = List.copyOf(book.getAuthors());
        List<String> subjects = List.copyOf(book.getSubjects());
        List<BookCopy> copies = bookCopyRepository.findByBookIsbn13OrderByBarcodeAsc(trimmed);

        EnumMap<BookCopyStatus, Long> statusCounts = emptyStatusCounts();
        List<BookDetail.CopyItem> copyItems = copies.stream()
                .map(copy -> {
                    statusCounts.merge(copy.getStatus(), 1L, Long::sum);
                    return new BookDetail.CopyItem(copy.getBarcode(), copy.getStatus());
                })
                .toList();

        long totalCopies = copies.size();
        long availableCopies = statusCounts.getOrDefault(BookCopyStatus.AVAILABLE, 0L);

        return new BookDetail(
                book.getIsbn13(),
                book.getTitle(),
                book.getSubtitle(),
                authors,
                book.getPublisher(),
                book.getFirstPublishYear(),
                book.getCategory(),
                subjects,
                book.getPageCount(),
                book.getCoverId(),
                book.getCoverUrl(),
                book.getOpenLibraryWorkKey(),
                book.isReferenceOnly(),
                copyItems,
                totalCopies,
                availableCopies,
                Collections.unmodifiableMap(statusCounts)
        );
    }

    public List<String> listCategories() {
        return bookRepository.findDistinctCategories();
    }

    public CatalogStats getCatalogStats() {
        long totalBooks = bookRepository.count();
        long totalCopies = bookCopyRepository.count();
        long categoryCount = bookRepository.findDistinctCategories().size();
        long referenceOnlyCount = bookRepository.countByReferenceOnlyTrue();
        return new CatalogStats(totalBooks, totalCopies, categoryCount, referenceOnlyCount);
    }

    private Map<Long, List<String>> loadAuthorsByBookId(List<Long> bookIds) {
        Map<Long, List<String>> map = new HashMap<>();
        for (Book book : bookRepository.findAllByIdInWithAuthors(bookIds)) {
            map.put(book.getId(), List.copyOf(book.getAuthors()));
        }
        return map;
    }

    private Map<Long, EnumMap<BookCopyStatus, Long>> loadCopyCountsByBookId(List<Long> bookIds) {
        Map<Long, EnumMap<BookCopyStatus, Long>> map = new HashMap<>();
        for (Object[] row : bookCopyRepository.countCopiesByBookIdsAndStatus(bookIds)) {
            Long bookId = (Long) row[0];
            BookCopyStatus status = (BookCopyStatus) row[1];
            Long count = (Long) row[2];
            map.computeIfAbsent(bookId, id -> emptyStatusCounts()).put(status, count);
        }
        return map;
    }

    private BookSummary toSummary(
            Book book,
            Map<Long, List<String>> authorsByBookId,
            Map<Long, EnumMap<BookCopyStatus, Long>> copyCountsByBookId
    ) {
        List<String> authors = authorsByBookId.getOrDefault(book.getId(), List.of());
        EnumMap<BookCopyStatus, Long> counts = copyCountsByBookId.getOrDefault(book.getId(), emptyStatusCounts());
        long totalCopies = counts.values().stream().mapToLong(Long::longValue).sum();
        long availableCopies = counts.getOrDefault(BookCopyStatus.AVAILABLE, 0L);

        return new BookSummary(
                book.getIsbn13(),
                book.getTitle(),
                book.getSubtitle(),
                authors,
                book.getPublisher(),
                book.getFirstPublishYear(),
                book.getCategory(),
                book.isReferenceOnly(),
                totalCopies,
                availableCopies
        );
    }

    private static EnumMap<BookCopyStatus, Long> emptyStatusCounts() {
        EnumMap<BookCopyStatus, Long> counts = new EnumMap<>(BookCopyStatus.class);
        for (BookCopyStatus status : BookCopyStatus.values()) {
            counts.put(status, 0L);
        }
        return counts;
    }
}
