/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for FineSettlementService pay/waive rules, BR-010 active-loan guard, and BR-011 unblock calculation (LMS-011).
 */
package edu.adu.lms.unit;

import edu.adu.lms.circulation.FineDetailView;
import edu.adu.lms.circulation.FineSettlementRejectedException;
import edu.adu.lms.circulation.FineSettlementResult;
import edu.adu.lms.circulation.FineSettlementService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FineSettlementServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock private FineRepository fineRepository;
    @Mock private LoanRepository loanRepository;
    @Mock private LibrarianRepository librarianRepository;

    private FineSettlementService service;
    private Member member;
    private Librarian librarian;
    private BookCopy copy;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new FineSettlementService(fineRepository, loanRepository, librarianRepository, clock);
        member = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        librarian = new Librarian("syn-lib-0001", "Lib", "lib@synthetic.lms.local");
        Book book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        copy = new BookCopy("LMS-COPY-1001", book, BookCopyStatus.AVAILABLE);
    }

    @Test
    @DisplayName("loadDetail marks closed UNPAID fine settleable and ACTIVE loan fine blocked")
    void loadDetailSettleability() {
        Loan returned = new Loan("L1", member, copy, TODAY.minusDays(40), TODAY.minusDays(10), TODAY.minusDays(5), LoanStatus.RETURNED, 0, null, null, null);
        Fine f1 = new Fine("FINE-1", returned, null, 5, new BigDecimal("1.25"), "TRY", FineStatus.UNPAID, TODAY.minusDays(5), null);
        when(fineRepository.findByFineIdWithDetails("FINE-1")).thenReturn(Optional.of(f1));
        when(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-0001", FineStatus.UNPAID)).thenReturn(List.of(f1));
        when(loanRepository.countByMemberMemberIdAndStatusAndDueDateBefore("SYN-STU-0001", LoanStatus.ACTIVE, TODAY)).thenReturn(0L);

        FineDetailView detail = service.loadDetail("FINE-1");
        assertThat(detail.settleable()).isTrue();
        assertThat(detail.blockedReason()).isNull();

        Loan active = new Loan("L2", member, copy, TODAY.minusDays(40), TODAY.minusDays(10), null, LoanStatus.ACTIVE, 0, null, null, null);
        Fine f2 = new Fine("FINE-2", active, null, 10, new BigDecimal("2.50"), "TRY", FineStatus.UNPAID, TODAY, null);
        when(fineRepository.findByFineIdWithDetails("FINE-2")).thenReturn(Optional.of(f2));
        FineDetailView blocked = service.loadDetail("FINE-2");
        assertThat(blocked.settleable()).isFalse();
        assertThat(blocked.blockedReason()).contains("BR-010");
    }

    @Test
    @DisplayName("payFine settles RETURNED loan fine and reports unblocked")
    void payFineUnblocks() {
        Loan returned = new Loan("L1", member, copy, TODAY.minusDays(40), TODAY.minusDays(10), TODAY.minusDays(5), LoanStatus.RETURNED, 0, null, null, null);
        Fine f = new Fine("FINE-1", returned, null, 5, new BigDecimal("1.25"), "TRY", FineStatus.UNPAID, TODAY.minusDays(5), null);
        when(fineRepository.findByFineIdWithDetails("FINE-1")).thenReturn(Optional.of(f));
        when(librarianRepository.findByUsernameIgnoreCase("syn-lib-0001")).thenReturn(Optional.of(librarian));
        when(fineRepository.saveAndFlush(any(Fine.class))).thenAnswer(i -> i.getArgument(0));
        when(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-0001", FineStatus.UNPAID)).thenReturn(List.of());
        when(loanRepository.existsByMemberMemberIdAndStatusAndDueDateBefore("SYN-STU-0001", LoanStatus.ACTIVE, TODAY)).thenReturn(false);

        FineSettlementResult res = service.payFine("FINE-1", "syn-lib-0001");
        assertThat(res.newStatus()).isEqualTo(FineStatus.PAID);
        assertThat(res.memberUnblocked()).isTrue();
    }

    @Test
    @DisplayName("waiveFine rejects blank fineId, missing fine, already settled, ACTIVE loan, and missing librarian")
    void rejectBranches() {
        assertThatThrownBy(() -> service.waiveFine("  ", "syn-lib-0001"))
                .isInstanceOf(FineSettlementRejectedException.class).extracting("code").isEqualTo("FINE_NOT_FOUND");

        Loan active = new Loan("L1", member, copy, TODAY.minusDays(40), TODAY.minusDays(10), null, LoanStatus.ACTIVE, 0, null, null, null);
        Fine activeFine = new Fine("FINE-A", active, null, 5, new BigDecimal("1.25"), "TRY", FineStatus.UNPAID, TODAY, null);
        when(fineRepository.findByFineIdWithDetails("FINE-A")).thenReturn(Optional.of(activeFine));
        assertThatThrownBy(() -> service.waiveFine("FINE-A", "syn-lib-0001"))
                .isInstanceOf(FineSettlementRejectedException.class).extracting("code").isEqualTo("LOAN_STILL_ACTIVE");

        Loan ret = new Loan("L2", member, copy, TODAY.minusDays(40), TODAY.minusDays(10), TODAY.minusDays(5), LoanStatus.RETURNED, 0, null, null, null);
        Fine paidFine = new Fine("FINE-P", ret, librarian, 5, new BigDecimal("1.25"), "TRY", FineStatus.PAID, TODAY.minusDays(5), TODAY.minusDays(1));
        when(fineRepository.findByFineIdWithDetails("FINE-P")).thenReturn(Optional.of(paidFine));
        assertThatThrownBy(() -> service.payFine("FINE-P", "syn-lib-0001"))
                .isInstanceOf(FineSettlementRejectedException.class).extracting("code").isEqualTo("ALREADY_SETTLED");

        Fine unpaid = new Fine("FINE-U", ret, null, 5, new BigDecimal("1.25"), "TRY", FineStatus.UNPAID, TODAY.minusDays(5), null);
        when(fineRepository.findByFineIdWithDetails("FINE-U")).thenReturn(Optional.of(unpaid));
        when(librarianRepository.findByUsernameIgnoreCase("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.payFine("FINE-U", "missing"))
                .isInstanceOf(FineSettlementRejectedException.class).extracting("code").isEqualTo("LIBRARIAN_NOT_FOUND");
    }
}
