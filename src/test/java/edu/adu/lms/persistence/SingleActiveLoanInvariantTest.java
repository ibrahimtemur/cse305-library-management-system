/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies LMS-001 AC-2 single active loan invariant per BookCopy barcode (BR-017).
 */
package edu.adu.lms.persistence;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class SingleActiveLoanInvariantTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Test
    @DisplayName("AC-2: Saving a second ACTIVE loan for the same BookCopy barcode is rejected")
    void secondActiveLoanForSameCopyBarcodeIsRejected() {
        Book book = bookRepository.saveAndFlush(sampleBook("9780000000030"));
        BookCopy copy = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9030", book, BookCopyStatus.LOANED));
        Member m1 = memberRepository.saveAndFlush(sampleMember("SYN-STU-9030", "syn-stu-9030@synthetic.lms.local"));
        Member m2 = memberRepository.saveAndFlush(sampleMember("SYN-STU-9031", "syn-stu-9031@synthetic.lms.local"));

        Loan firstActive = loanRepository.saveAndFlush(new Loan(
                "LOAN-9030", m1, copy, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
                null, LoanStatus.ACTIVE, 0, null, null, null
        ));
        assertThat(firstActive.getActiveCopyBarcode()).isEqualTo("LMS-COPY-9030");

        Loan secondActive = new Loan(
                "LOAN-9031", m2, copy, LocalDate.of(2026, 10, 2), LocalDate.of(2026, 11, 1),
                null, LoanStatus.ACTIVE, 0, null, null, null
        );

        assertThatThrownBy(() -> loanRepository.saveAndFlush(secondActive))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Multiple RETURNED loans for the same BookCopy are allowed")
    void multipleReturnedLoansForSameCopyAreAllowed() {
        Book book = bookRepository.saveAndFlush(sampleBook("9780000000031"));
        BookCopy copy = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9031", book, BookCopyStatus.AVAILABLE));
        Member member = memberRepository.saveAndFlush(sampleMember("SYN-STU-9032", "syn-stu-9032@synthetic.lms.local"));

        Loan r1 = loanRepository.saveAndFlush(new Loan(
                "LOAN-9032", member, copy, LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31),
                LocalDate.of(2026, 8, 20), LoanStatus.RETURNED, 0, null, null, null
        ));
        Loan r2 = loanRepository.saveAndFlush(new Loan(
                "LOAN-9033", member, copy, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 9, 25), LoanStatus.RETURNED, 0, null, null, null
        ));

        assertThat(r1.getActiveCopyBarcode()).isNull();
        assertThat(r2.getActiveCopyBarcode()).isNull();
        assertThat(loanRepository.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("Transitioning an ACTIVE loan to RETURNED releases the copy for a new ACTIVE loan")
    void returningActiveLoanAllowsNewActiveLoan() {
        Book book = bookRepository.saveAndFlush(sampleBook("9780000000032"));
        BookCopy copy = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9032", book, BookCopyStatus.LOANED));
        Member m1 = memberRepository.saveAndFlush(sampleMember("SYN-STU-9033", "syn-stu-9033@synthetic.lms.local"));
        Member m2 = memberRepository.saveAndFlush(sampleMember("SYN-STU-9034", "syn-stu-9034@synthetic.lms.local"));

        Loan first = loanRepository.saveAndFlush(new Loan(
                "LOAN-9034", m1, copy, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1),
                null, LoanStatus.ACTIVE, 0, null, null, null
        ));

        first.setStatus(LoanStatus.RETURNED);
        first.setReturnDate(LocalDate.of(2026, 9, 20));
        loanRepository.saveAndFlush(first);
        assertThat(first.getActiveCopyBarcode()).isNull();

        Loan nextActive = loanRepository.saveAndFlush(new Loan(
                "LOAN-9035", m2, copy, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
                null, LoanStatus.ACTIVE, 0, null, null, null
        ));
        assertThat(nextActive.getActiveCopyBarcode()).isEqualTo("LMS-COPY-9032");
    }

    @Test
    @DisplayName("LOST loans clear activeCopyBarcode and two ACTIVE loans on distinct copies succeed")
    void lostLoanClearsActiveBarcodeAndDistinctCopiesAllowActiveLoans() {
        Book book = bookRepository.saveAndFlush(sampleBook("9780000000033"));
        BookCopy copy1 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9033", book, BookCopyStatus.LOST));
        BookCopy copy2 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9034", book, BookCopyStatus.LOANED));
        BookCopy copy3 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9035", book, BookCopyStatus.LOANED));
        Member member = memberRepository.saveAndFlush(sampleMember("SYN-STU-9035", "syn-stu-9035@synthetic.lms.local"));

        Loan lostLoan = loanRepository.saveAndFlush(new Loan(
                "LOAN-9036", member, copy1, LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31),
                null, LoanStatus.LOST, 0, null, LocalDate.of(2026, 10, 10), null
        ));
        Loan activeCopy2 = loanRepository.saveAndFlush(new Loan(
                "LOAN-9037", member, copy2, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
                null, LoanStatus.ACTIVE, 0, null, null, null
        ));
        Loan activeCopy3 = loanRepository.saveAndFlush(new Loan(
                "LOAN-9038", member, copy3, LocalDate.of(2026, 10, 2), LocalDate.of(2026, 11, 1),
                null, LoanStatus.ACTIVE, 0, null, null, null
        ));

        assertThat(lostLoan.getActiveCopyBarcode()).isNull();
        assertThat(activeCopy2.getActiveCopyBarcode()).isEqualTo("LMS-COPY-9034");
        assertThat(activeCopy3.getActiveCopyBarcode()).isEqualTo("LMS-COPY-9035");
    }

    private Book sampleBook(String isbn13) {
        return new Book(
                isbn13, "Invariant Book", null, List.of("Author"), "Publisher",
                2023, "Software Engineering", List.of("Testing"), 300, 300L,
                "https://covers.openlibrary.org/b/id/300-M.jpg", "/works/OL300W", false
        );
    }

    private Member sampleMember(String memberId, String email) {
        return new Member(
                memberId, "Mert", "Aydin", email,
                MemberType.STUDENT, MemberStatus.ACTIVE, "Computer Engineering", LocalDate.of(2026, 9, 1)
        );
    }
}
