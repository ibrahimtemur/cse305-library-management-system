/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure unit tests for FineCalculator boundary, end-date precedence, precision, and uncapped tariff rules (LMS-009).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FineCalculatorTest {

    private static final LocalDate DUE = LocalDate.of(2026, 12, 1);

    private Loan sampleLoan(LocalDate dueDate, LocalDate returnDate, LocalDate lostReportedOn, LoanStatus status) {
        Member member = new Member(
                "SYN-STU-9001", "Test", "Borrower", "test9001@synthetic.lms.local",
                MemberType.STUDENT, MemberStatus.ACTIVE, "Computer Engineering", dueDate.minusDays(60)
        );
        Book book = new Book(
                "9780132350884", "Clean Code", null, List.of("Robert C. Martin"),
                "Prentice Hall", 2008, "Software", List.of("SE"), 464, null, null, null, false
        );
        BookCopy copy = new BookCopy("LMS-COPY-9001", book, BookCopyStatus.LOANED);
        return new Loan(
                "LOAN-9001", member, copy, dueDate.minusDays(30), dueDate, returnDate,
                status, 0, null, lostReportedOn, null
        );
    }

    @Test
    @DisplayName("AC-a (BR-007): endDate == dueDate yields 0 overdue days and 0.00 TRY (no grace period)")
    void dueDateEqualsEndDateHasZeroFine() {
        Loan loan = sampleLoan(DUE, null, null, LoanStatus.ACTIVE);

        FineAssessment assessment = FineCalculator.assess(loan, DUE);

        assertThat(assessment.effectiveEndDate()).isEqualTo(DUE);
        assertThat(assessment.overdueDays()).isZero();
        assertThat(assessment.amount()).isEqualByComparingTo("0.00");
        assertThat(assessment.amount().scale()).isEqualTo(2);
        assertThat(assessment.currency()).isEqualTo("TRY");
        assertThat(assessment.overdue()).isFalse();
    }

    @Test
    @DisplayName("BR-007: endDate before dueDate yields 0 overdue days and 0.00 TRY")
    void endDateBeforeDueDateHasZeroFine() {
        assertThat(FineCalculator.overdueDays(DUE, DUE.minusDays(5))).isZero();
        assertThat(FineCalculator.calculateAmount(0)).isEqualByComparingTo("0.00");
        assertThat(FineCalculator.calculateAmount(0).scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC-b (BR-008): 1 overdue day yields 0.25 TRY")
    void oneDayOverdueYieldsQuarterLira() {
        Loan loan = sampleLoan(DUE, null, null, LoanStatus.ACTIVE);

        FineAssessment assessment = FineCalculator.assess(loan, DUE.plusDays(1));

        assertThat(assessment.overdueDays()).isEqualTo(1);
        assertThat(assessment.amount()).isEqualByComparingTo("0.25");
        assertThat(assessment.amount().scale()).isEqualTo(2);
        assertThat(assessment.currency()).isEqualTo("TRY");
        assertThat(assessment.overdue()).isTrue();
    }

    @Test
    @DisplayName("BR-008: 10 overdue days yield 2.50 TRY and 400 overdue days yield 100.00 TRY")
    void linearTariffCalculation() {
        assertThat(FineCalculator.calculateAmount(10)).isEqualByComparingTo("2.50");
        assertThat(FineCalculator.calculateAmount(10).scale()).isEqualTo(2);
        assertThat(FineCalculator.calculateAmount(400)).isEqualByComparingTo("100.00");
        assertThat(FineCalculator.calculateAmount(400).scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC-c (BR-009): 2000 overdue days yield 500.00 TRY with no 250.00 TRY cap")
    void twoThousandDaysUncapped() {
        Loan loan = sampleLoan(DUE, null, null, LoanStatus.ACTIVE);

        FineAssessment assessment = FineCalculator.assess(loan, DUE.plusDays(2000));

        assertThat(assessment.overdueDays()).isEqualTo(2000);
        assertThat(assessment.amount()).isEqualByComparingTo("500.00");
        assertThat(assessment.amount().scale()).isEqualTo(2);
        assertThat(assessment.overdue()).isTrue();
    }

    @Test
    @DisplayName("AC-d (BR-007, BR-015): lostReportedOn overrides returnDate and referenceDate")
    void lostReportedOnTakesHighestPrecedence() {
        LocalDate lostDate = DUE.plusDays(6);
        Loan loan = sampleLoan(DUE, DUE.plusDays(20), lostDate, LoanStatus.LOST);

        LocalDate endDate = FineCalculator.effectiveEndDate(loan, DUE.plusDays(100));
        FineAssessment assessment = FineCalculator.assess(loan, DUE.plusDays(100));

        assertThat(endDate).isEqualTo(lostDate);
        assertThat(assessment.overdueDays()).isEqualTo(6);
        assertThat(assessment.amount()).isEqualByComparingTo("1.50");
    }

    @Test
    @DisplayName("AC-d (BR-007): returnDate overrides referenceDate when lostReportedOn is null")
    void returnDateOverridesReferenceDate() {
        LocalDate returnDate = DUE.plusDays(4);
        Loan loan = sampleLoan(DUE, returnDate, null, LoanStatus.RETURNED);

        LocalDate endDate = FineCalculator.effectiveEndDate(loan, DUE.plusDays(50));
        FineAssessment assessment = FineCalculator.assess(loan, DUE.plusDays(50));

        assertThat(endDate).isEqualTo(returnDate);
        assertThat(assessment.overdueDays()).isEqualTo(4);
        assertThat(assessment.amount()).isEqualByComparingTo("1.00");
    }

    @Test
    @DisplayName("AC-d (BR-007): active loan without returnDate or lostReportedOn uses referenceDate")
    void activeLoanUsesReferenceDate() {
        LocalDate ref = DUE.plusDays(12);
        Loan loan = sampleLoan(DUE, null, null, LoanStatus.ACTIVE);

        assertThat(FineCalculator.effectiveEndDate(loan, ref)).isEqualTo(ref);
    }

    @Test
    @DisplayName("Validation: null dates/loan and negative overdueDays are rejected")
    void rejectsNullsAndNegativeDays() {
        assertThatThrownBy(() -> FineCalculator.calculateAmount(-1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> FineCalculator.overdueDays(null, DUE))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FineCalculator.overdueDays(DUE, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FineCalculator.effectiveEndDate(null, DUE))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FineCalculator.effectiveEndDate(sampleLoan(DUE, null, null, LoanStatus.ACTIVE), null))
                .isInstanceOf(NullPointerException.class);
        assertThat(FineCalculator.DAILY_FINE_RATE).isEqualByComparingTo(new BigDecimal("0.25"));
    }
}
