/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Mutable form-backing DTO for librarian Book create and edit actions (LMS-005).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.Book;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Arrays;
import java.util.List;

public class BookForm {

    public static final int MAX_AUTHOR_LENGTH = 128;
    public static final int MAX_SUBJECT_LENGTH = 128;

    private String isbn13;

    @NotBlank(message = "Title is required.")
    @Size(max = 255, message = "Title must not exceed 255 characters.")
    private String title;

    @Size(max = 255, message = "Subtitle must not exceed 255 characters.")
    private String subtitle;

    @NotBlank(message = "At least one author is required.")
    private String authorsText;

    @Size(max = 255, message = "Publisher must not exceed 255 characters.")
    private String publisher;

    @Min(value = 1400, message = "First publish year must be >= 1400.")
    @Max(value = 2100, message = "First publish year must be <= 2100.")
    private Integer firstPublishYear;

    @NotBlank(message = "Category is required.")
    @Size(max = 64, message = "Category must not exceed 64 characters.")
    private String category;

    private String subjectsText;

    @Min(value = 1, message = "Page count must be at least 1.")
    private Integer pageCount;

    @Size(max = 64, message = "Open Library work key must not exceed 64 characters.")
    private String openLibraryWorkKey;

    private boolean referenceOnly;

    public static BookForm fromBook(Book book) {
        BookForm form = new BookForm();
        form.setIsbn13(book.getIsbn13());
        form.setTitle(book.getTitle());
        form.setSubtitle(book.getSubtitle());
        form.setAuthorsText(book.getAuthors() == null ? "" : String.join(", ", book.getAuthors()));
        form.setPublisher(book.getPublisher());
        form.setFirstPublishYear(book.getFirstPublishYear());
        form.setCategory(book.getCategory());
        form.setSubjectsText(book.getSubjects() == null ? "" : String.join(", ", book.getSubjects()));
        form.setPageCount(book.getPageCount());
        form.setOpenLibraryWorkKey(book.getOpenLibraryWorkKey());
        form.setReferenceOnly(book.isReferenceOnly());
        return form;
    }

    public List<String> parseAuthors() {
        if (authorsText == null || authorsText.isBlank()) {
            return List.of();
        }
        return Arrays.stream(authorsText.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public List<String> parseSubjects() {
        if (subjectsText == null || subjectsText.isBlank()) {
            return List.of();
        }
        return Arrays.stream(subjectsText.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public boolean hasOversizedAuthor() {
        return parseAuthors().stream().anyMatch(author -> author.length() > MAX_AUTHOR_LENGTH);
    }

    public boolean hasOversizedSubject() {
        return parseSubjects().stream().anyMatch(subject -> subject.length() > MAX_SUBJECT_LENGTH);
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

    public String getAuthorsText() {
        return authorsText;
    }

    public void setAuthorsText(String authorsText) {
        this.authorsText = authorsText;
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

    public String getSubjectsText() {
        return subjectsText;
    }

    public void setSubjectsText(String subjectsText) {
        this.subjectsText = subjectsText;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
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
}
