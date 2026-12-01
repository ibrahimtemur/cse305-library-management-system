/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Loan JPA entity enforcing the single ACTIVE loan per copy invariant and derived lost-book compensation.
 */
package edu.adu.lms.domain;

import edu.adu.lms.domain.enums.LoanStatus;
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
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "loans")
public class Loan {

    private static final BigDecimal COMPENSATION_MULTIPLIER = new BigDecimal("2.00");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loan_id", nullable = false, unique = true, length = 32)
    private String loanId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_copy_id", nullable = false)
    private BookCopy bookCopy;

    @Column(name = "checkout_date", nullable = false)
    private LocalDate checkoutDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private LoanStatus status;

    @Column(name = "renewal_count", nullable = false)
    private Integer renewalCount = 0;

    @Column(name = "renewed_on")
    private LocalDate renewedOn;

    @Column(name = "lost_reported_on")
    private LocalDate lostReportedOn;

    @Column(name = "appraised_value", precision = 10, scale = 2)
    private BigDecimal appraisedValue;

    // Technical column enforcing at most one ACTIVE loan per copyBarcode in H2 (AC-2 / BR-017).
    @Column(name = "active_copy_barcode", unique = true, length = 32)
    private String activeCopyBarcode;

    protected Loan() {
    }

    public Loan(
            String loanId,
            Member member,
            BookCopy bookCopy,
            LocalDate checkoutDate,
            LocalDate dueDate,
            LocalDate returnDate,
            LoanStatus status,
            Integer renewalCount,
            LocalDate renewedOn,
            LocalDate lostReportedOn,
            BigDecimal appraisedValue
    ) {
        this.loanId = loanId;
        this.member = member;
        this.bookCopy = bookCopy;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
        this.renewalCount = renewalCount == null ? 0 : renewalCount;
        this.renewedOn = renewedOn;
        this.lostReportedOn = lostReportedOn;
        this.appraisedValue = appraisedValue;
        syncActiveCopyBarcode();
    }

    @PrePersist
    @PreUpdate
    void syncActiveCopyBarcode() {
        if (this.status == LoanStatus.ACTIVE && this.bookCopy != null) {
            this.activeCopyBarcode = this.bookCopy.getBarcode();
        } else {
            this.activeCopyBarcode = null;
        }
    }

    @Transient
    public BigDecimal getCompensationAmount() {
        if (appraisedValue == null) {
            return null;
        }
        return appraisedValue.multiply(COMPENSATION_MULTIPLIER).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public String getLoanId() {
        return loanId;
    }

    public void setLoanId(String loanId) {
        this.loanId = loanId;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public BookCopy getBookCopy() {
        return bookCopy;
    }

    public void setBookCopy(BookCopy bookCopy) {
        this.bookCopy = bookCopy;
        syncActiveCopyBarcode();
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public void setCheckoutDate(LocalDate checkoutDate) {
        this.checkoutDate = checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
        syncActiveCopyBarcode();
    }

    public Integer getRenewalCount() {
        return renewalCount;
    }

    public void setRenewalCount(Integer renewalCount) {
        this.renewalCount = renewalCount == null ? 0 : renewalCount;
    }

    public LocalDate getRenewedOn() {
        return renewedOn;
    }

    public void setRenewedOn(LocalDate renewedOn) {
        this.renewedOn = renewedOn;
    }

    public LocalDate getLostReportedOn() {
        return lostReportedOn;
    }

    public void setLostReportedOn(LocalDate lostReportedOn) {
        this.lostReportedOn = lostReportedOn;
    }

    public BigDecimal getAppraisedValue() {
        return appraisedValue;
    }

    public void setAppraisedValue(BigDecimal appraisedValue) {
        this.appraisedValue = appraisedValue;
    }

    public String getActiveCopyBarcode() {
        return activeCopyBarcode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Loan other)) {
            return false;
        }
        return loanId != null && Objects.equals(loanId, other.loanId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
