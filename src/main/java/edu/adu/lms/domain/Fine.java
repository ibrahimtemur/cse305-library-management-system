/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Overdue fine JPA entity linked to one Loan and optionally settled by a Librarian.
 */
package edu.adu.lms.domain;

import edu.adu.lms.domain.enums.FineStatus;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "fines")
public class Fine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fine_id", nullable = false, unique = true, length = 32)
    private String fineId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", nullable = false, unique = true)
    private Loan loan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settled_by_librarian_id")
    private Librarian settledBy;

    @Column(name = "overdue_days", nullable = false)
    private Integer overdueDays;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "TRY";

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FineStatus status;

    @Column(name = "assessed_on", nullable = false)
    private LocalDate assessedOn;

    @Column(name = "settled_on")
    private LocalDate settledOn;

    protected Fine() {
    }

    public Fine(
            String fineId,
            Loan loan,
            Librarian settledBy,
            Integer overdueDays,
            BigDecimal amount,
            String currency,
            FineStatus status,
            LocalDate assessedOn,
            LocalDate settledOn
    ) {
        this.fineId = fineId;
        this.loan = loan;
        this.settledBy = settledBy;
        this.overdueDays = overdueDays;
        this.amount = amount;
        this.currency = currency == null ? "TRY" : currency;
        this.status = status;
        this.assessedOn = assessedOn;
        this.settledOn = settledOn;
    }

    public Long getId() {
        return id;
    }

    public String getFineId() {
        return fineId;
    }

    public void setFineId(String fineId) {
        this.fineId = fineId;
    }

    public Loan getLoan() {
        return loan;
    }

    public void setLoan(Loan loan) {
        this.loan = loan;
    }

    public Librarian getSettledBy() {
        return settledBy;
    }

    public void setSettledBy(Librarian settledBy) {
        this.settledBy = settledBy;
    }

    public Integer getOverdueDays() {
        return overdueDays;
    }

    public void setOverdueDays(Integer overdueDays) {
        this.overdueDays = overdueDays;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency == null ? "TRY" : currency;
    }

    public FineStatus getStatus() {
        return status;
    }

    public void setStatus(FineStatus status) {
        this.status = status;
    }

    public LocalDate getAssessedOn() {
        return assessedOn;
    }

    public void setAssessedOn(LocalDate assessedOn) {
        this.assessedOn = assessedOn;
    }

    public LocalDate getSettledOn() {
        return settledOn;
    }

    public void setSettledOn(LocalDate settledOn) {
        this.settledOn = settledOn;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Fine other)) {
            return false;
        }
        return fineId != null && Objects.equals(fineId, other.fineId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
