/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Physical book copy JPA entity linked to a bibliographic Book title.
 */
package edu.adu.lms.domain;

import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.state.BookCopyState;
import edu.adu.lms.domain.state.BookCopyStates;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "book_copies")
public class BookCopy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "barcode", nullable = false, unique = true, length = 32)
    private String barcode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BookCopyStatus status;

    protected BookCopy() {
    }

    public BookCopy(String barcode, Book book, BookCopyStatus status) {
        this.barcode = barcode;
        this.book = book;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public BookCopyStatus getStatus() {
        return status;
    }

    public void setStatus(BookCopyStatus status) {
        this.status = status;
    }

    public BookCopyState currentState() {
        return BookCopyStates.of(this.status);
    }

    public void transitionTo(BookCopyStatus targetStatus) {
        BookCopyState state = currentState();
        this.status = state.transition(this, targetStatus);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BookCopy other)) {
            return false;
        }
        return barcode != null && Objects.equals(barcode, other.barcode);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
