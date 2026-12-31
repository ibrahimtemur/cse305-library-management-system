/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: GoF Observer domain event published when a loaned copy is returned inside a transaction (LMS-017).
 */
package edu.adu.lms.circulation;

import java.time.LocalDate;

public class BookReturnedEvent {

    private final String isbn13;
    private final String copyBarcode;
    private final LocalDate returnDate;

    private String promotedReservationId;
    private String promotedMemberId;
    private LocalDate holdUntil;

    public BookReturnedEvent(String isbn13, String copyBarcode, LocalDate returnDate) {
        this.isbn13 = isbn13;
        this.copyBarcode = copyBarcode;
        this.returnDate = returnDate;
    }

    public String getIsbn13() {
        return isbn13;
    }

    public String getCopyBarcode() {
        return copyBarcode;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getPromotedReservationId() {
        return promotedReservationId;
    }

    public String getPromotedMemberId() {
        return promotedMemberId;
    }

    public LocalDate getHoldUntil() {
        return holdUntil;
    }

    public boolean isPromotedToHold() {
        return promotedReservationId != null;
    }

    public void markPromoted(String reservationId, String memberId, LocalDate holdUntil) {
        this.promotedReservationId = reservationId;
        this.promotedMemberId = memberId;
        this.holdUntil = holdUntil;
    }
}
