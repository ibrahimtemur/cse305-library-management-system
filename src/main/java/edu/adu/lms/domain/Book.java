/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Bibliographic title JPA entity matching the HW01 domain model.
 */
package edu.adu.lms.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "isbn13", nullable = false, unique = true, length = 13)
    private String isbn13;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "subtitle", length = 255)
    private String subtitle;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "book_authors", joinColumns = @JoinColumn(name = "book_id"))
    @OrderColumn(name = "author_order")
    @Column(name = "author", nullable = false, length = 128)
    private List<String> authors = new ArrayList<>();

    @Column(name = "publisher", length = 255)
    private String publisher;

    @Column(name = "first_publish_year")
    private Integer firstPublishYear;

    @Column(name = "category", nullable = false, length = 64)
    private String category;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "book_subjects", joinColumns = @JoinColumn(name = "book_id"))
    @OrderColumn(name = "subject_order")
    @Column(name = "subject", nullable = false, length = 128)
    private List<String> subjects = new ArrayList<>();

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(name = "cover_id")
    private Long coverId;

    @Column(name = "cover_url", length = 512)
    private String coverUrl;

    @Column(name = "open_library_work_key", length = 64)
    private String openLibraryWorkKey;

    @Column(name = "reference_only", nullable = false)
    private boolean referenceOnly;

    protected Book() {
    }

    public Book(
            String isbn13,
            String title,
            String subtitle,
            List<String> authors,
            String publisher,
            Integer firstPublishYear,
            String category,
            List<String> subjects,
            Integer pageCount,
            Long coverId,
            String coverUrl,
            String openLibraryWorkKey,
            boolean referenceOnly
    ) {
        this.isbn13 = isbn13;
        this.title = title;
        this.subtitle = subtitle;
        this.authors = authors == null ? new ArrayList<>() : new ArrayList<>(authors);
        this.publisher = publisher;
        this.firstPublishYear = firstPublishYear;
        this.category = category;
        this.subjects = subjects == null ? new ArrayList<>() : new ArrayList<>(subjects);
        this.pageCount = pageCount;
        this.coverId = coverId;
        this.coverUrl = coverUrl;
        this.openLibraryWorkKey = openLibraryWorkKey;
        this.referenceOnly = referenceOnly;
    }

    public Long getId() {
        return id;
    }

    public String getIsbn13() {
        return isbn13;
    }

    public void setIsbn13(String isbn13) {
        this.isbn13 = isbn13;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public void setAuthors(List<String> authors) {
        this.authors = authors == null ? new ArrayList<>() : new ArrayList<>(authors);
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public Integer getFirstPublishYear() {
        return firstPublishYear;
    }

    public void setFirstPublishYear(Integer firstPublishYear) {
        this.firstPublishYear = firstPublishYear;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<String> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<String> subjects) {
        this.subjects = subjects == null ? new ArrayList<>() : new ArrayList<>(subjects);
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }

    public Long getCoverId() {
        return coverId;
    }

    public void setCoverId(Long coverId) {
        this.coverId = coverId;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getOpenLibraryWorkKey() {
        return openLibraryWorkKey;
    }

    public void setOpenLibraryWorkKey(String openLibraryWorkKey) {
        this.openLibraryWorkKey = openLibraryWorkKey;
    }

    public boolean isReferenceOnly() {
        return referenceOnly;
    }

    public void setReferenceOnly(boolean referenceOnly) {
        this.referenceOnly = referenceOnly;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Book other)) {
            return false;
        }
        return isbn13 != null && Objects.equals(isbn13, other.isbn13);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
