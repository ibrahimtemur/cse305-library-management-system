/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Read-only checkout eligibility evaluation report carrying summary metrics and all violations (LMS-007).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Member;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class EligibilityReport {

    private final String memberId;
    private final String barcode;
    private final Member member;
    private final BookCopy copy;
    private final long activeLoanCount;
    private final int quotaLimit;
    private final long overdueLoanCount;
    private final BigDecimal unpaidFineTotal;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private final List<CheckoutViolation> violations;

    public EligibilityReport(
            String memberId,
            String barcode,
            Member member,
            BookCopy copy,
            long activeLoanCount,
            int quotaLimit,
            long overdueLoanCount,
            BigDecimal unpaidFineTotal,
            LocalDate checkoutDate,
            LocalDate dueDate,
            List<CheckoutViolation> violations
    ) {
        this.memberId = memberId;
        this.barcode = barcode;
        this.member = member;
        this.copy = copy;
        this.activeLoanCount = activeLoanCount;
        this.quotaLimit = quotaLimit;
        this.overdueLoanCount = overdueLoanCount;
        this.unpaidFineTotal = unpaidFineTotal == null ? BigDecimal.ZERO : unpaidFineTotal;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.violations = violations == null ? List.of() : List.copyOf(violations);
    }

    public String getMemberId() {
        return memberId;
    }

    public String getBarcode() {
        return barcode;
    }

    public Member getMember() {
        return member;
    }

    public BookCopy getCopy() {
        return copy;
    }

    public long getActiveLoanCount() {
        return activeLoanCount;
    }

    public int getQuotaLimit() {
        return quotaLimit;
    }

    public long getOverdueLoanCount() {
        return overdueLoanCount;
    }

    public BigDecimal getUnpaidFineTotal() {
        return unpaidFineTotal;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public List<CheckoutViolation> getViolations() {
        return violations;
    }

    public boolean isEligible() {
        return member != null && copy != null && violations.isEmpty();
    }

    public boolean hasViolation(CheckoutViolationCode code) {
        return violations.stream().anyMatch(v -> v.code() == code);
    }
}
