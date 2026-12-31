/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for MemberAccountService self-service view assembly, cooldowns, and renewal flags (LMS-013, LMS-014, LMS-017).
 */
package edu.adu.lms.unit;

import edu.adu.lms.admin.MemberNotFoundException;
import edu.adu.lms.circulation.FineSummaryDto;
import edu.adu.lms.circulation.FineSummaryService;
import edu.adu.lms.circulation.MemberAccountService;
import edu.adu.lms.circulation.MemberAccountView;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.NotificationRepository;
import edu.adu.lms.repository.ReservationRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberAccountServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock private MemberRepository memberRepository;
    @Mock private LoanRepository loanRepository;
    @Mock private FineRepository fineRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private NotificationRepository notificationRepository;
    @Mock private FineSummaryService fineSummaryService;

    private MemberAccountService service;
    private Member member;
    private Book book;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new MemberAccountService(memberRepository, loanRepository, fineRepository,
                reservationRepository, notificationRepository, fineSummaryService, clock);
        member = new Member("SYN-STU-0001", "Ali", "Yilmaz", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY.minusDays(90));
        book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
    }

    @Test
    @DisplayName("loadByMemberId rejects blank and missing IDs")
    void loadRejectsInvalid() {
        assertThatThrownBy(() -> service.loadByMemberId(" ")).isInstanceOf(MemberNotFoundException.class);
        assertThatThrownBy(() -> service.loadById(null)).isInstanceOf(MemberNotFoundException.class);
        when(memberRepository.findByMemberIdIgnoreCase("NO")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.loadByMemberId("NO")).isInstanceOf(MemberNotFoundException.class);
    }

    @Test
    @DisplayName("loadByMemberId computes active loan renewal eligibility and 30-day cooldown")
    void buildsRenewalAndCooldownRows() {
        BookCopy c1 = new BookCopy("LMS-COPY-1001", book, BookCopyStatus.LOANED);
        BookCopy c2 = new BookCopy("LMS-COPY-1002", book, BookCopyStatus.AVAILABLE);
        Loan active = new Loan("L1", member, c1, TODAY.minusDays(5), TODAY.plusDays(25), null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan returnedRenewed = new Loan("L2", member, c2, TODAY.minusDays(50), TODAY.plusDays(10), TODAY.minusDays(10), LoanStatus.RETURNED, 1, TODAY.minusDays(25), null, null);

        when(memberRepository.findByMemberIdIgnoreCase("SYN-STU-0001")).thenReturn(Optional.of(member));
        when(loanRepository.findByMemberIdWithDetails("SYN-STU-0001")).thenReturn(List.of(active, returnedRenewed));
        when(fineRepository.findByMemberIdWithDetails("SYN-STU-0001")).thenReturn(List.of());
        when(reservationRepository.findByMemberIdWithDetails("SYN-STU-0001")).thenReturn(List.of());
        when(notificationRepository.findByMemberIdWithDetails("SYN-STU-0001")).thenReturn(List.of());
        when(fineSummaryService.summarize(eq(TODAY), eq(List.of()), eq(List.of())))
                .thenReturn(new FineSummaryDto(TODAY, 0, 0, 0, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0));
        when(reservationRepository.existsByBookIsbn13AndStatusIn(eq(book.getIsbn13()), any())).thenReturn(false);

        MemberAccountView view = service.loadByMemberId("SYN-STU-0001");
        assertThat(view.eligibleToBorrow()).isTrue();
        assertThat(view.activeLoans()).hasSize(1);
        assertThat(view.activeLoans().get(0).renewable()).isTrue();
        assertThat(view.activeCooldowns()).hasSize(1);
        assertThat(view.activeCooldowns().get(0).daysRemaining()).isEqualTo(20);
    }
}
