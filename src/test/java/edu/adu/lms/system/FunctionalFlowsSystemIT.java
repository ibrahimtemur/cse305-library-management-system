/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: End-to-end Selenium WebDriver 4 functional system tests ST-01..ST-24 and ST-28 covering happy and negative paths across all in-scope UC-01..UC-11.
 */
package edu.adu.lms.system;

import edu.adu.lms.circulation.FineSummaryDto;
import edu.adu.lms.circulation.FineSummaryService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import edu.adu.lms.system.pages.AdminPages;
import edu.adu.lms.system.pages.CatalogPage;
import edu.adu.lms.system.pages.DeskPage;
import edu.adu.lms.system.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FunctionalFlowsSystemIT extends BaseSeleniumSystemIT {

    @Autowired private BookRepository bookRepository;
    @Autowired private BookCopyRepository bookCopyRepository;
    @Autowired private MemberRepository memberRepository;
    @Autowired private LoanRepository loanRepository;
    @Autowired private FineRepository fineRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private FineSummaryService fineSummaryService;

    private String passwordFor(Member m) {
        return switch (m.getMemberType()) {
            case STUDENT -> "StudentPass2025!";
            case ACADEMIC_STAFF -> "FacultyPass2025!";
            case ADMINISTRATIVE_STAFF -> "AdminStaffPass2025!";
        };
    }

    private void loginAsLibrarian() {
        LoginPage login = new LoginPage(driver, wait);
        login.open(url(""));
        login.signIn("syn-lib-0001", "StaffPass2025!");
        wait.until(ExpectedConditions.urlContains("/admin/dashboard"));
        slowMo();
    }

    private void loginAsMember(String username, String password) {
        LoginPage login = new LoginPage(driver, wait);
        login.open(url(""));
        login.signIn(username, password);
        wait.until(ExpectedConditions.urlContains("/me/account"));
        slowMo();
    }

    @Test @Order(1)
    @DisplayName("ST-01 (UC-01 / LMS-004): Catalog search, filter, and book detail render matching records")
    void st01CatalogSearchAndDetailHappy() {
        loginAsLibrarian();
        CatalogPage catalog = new CatalogPage(driver, wait);
        catalog.open(url(""));
        Book anyBook = bookRepository.findAll().get(0);
        catalog.search(anyBook.getIsbn13());
        assertThat(driver.getPageSource()).contains(anyBook.getTitle());
        catalog.openBook(url(""), anyBook.getIsbn13());
        assertThat(driver.getPageSource()).contains(anyBook.getIsbn13());
        slowMo();
    }

    @Test @Order(2)
    @DisplayName("ST-02 (UC-01 / LMS-004): Unknown catalog ISBN returns custom offline 404 page")
    void st02CatalogUnknownIsbn404() {
        loginAsLibrarian();
        driver.get(url("/catalog/9999999999999"));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        assertThat(driver.getPageSource()).contains("404");
        slowMo();
    }

    @Test @Order(3)
    @DisplayName("ST-03 (UC-03 / LMS-005): Librarian registers new book and physical copy")
    void st03AddBookAndCopyHappy() {
        loginAsLibrarian();
        driver.get(url("/admin/books/new"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("isbn13"))).sendKeys("9781999999001");
        driver.findElement(By.name("title")).sendKeys("Refactoring Selenium E2E");
        driver.findElement(By.name("authorsText")).sendKeys("Martin Fowler");
        driver.findElement(By.name("category")).sendKeys("Computer Science");
        driver.findElement(By.cssSelector("main form[method='post'] button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("/admin/books/9781999999001/copies"));

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("barcode"))).sendKeys("LMS-COPY-99881");
        driver.findElement(By.cssSelector("form[action$='/copies'] button[type='submit']")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("main"), "LMS-COPY-99881"));
        assertThat(bookCopyRepository.existsByBarcode("LMS-COPY-99881")).isTrue();
        slowMo();
    }

    @Test @Order(4)
    @DisplayName("ST-04 (UC-03 / LMS-005): Invalid or duplicate ISBN is rejected on book creation")
    void st04AddBookInvalidIsbnRejected() {
        loginAsLibrarian();
        driver.get(url("/admin/books/new"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("isbn13"))).sendKeys("123-INVALID");
        driver.findElement(By.name("title")).sendKeys("Bad ISBN Book");
        driver.findElement(By.name("authorsText")).sendKeys("Author");
        driver.findElement(By.name("category")).sendKeys("CS");
        driver.findElement(By.cssSelector("main form[method='post'] button[type='submit']")).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".field-error, .alert-error")));
        assertThat(driver.getCurrentUrl()).contains("/admin/books");
        slowMo();
    }

    @Test @Order(5)
    @DisplayName("ST-05 (UC-04 / LMS-006): Librarian creates synthetic member and suspends/reactivates account")
    void st05CreateAndToggleMemberHappy() {
        loginAsLibrarian();
        driver.get(url("/admin/members/new"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("memberId"))).sendKeys("SYN-STU-9801");
        driver.findElement(By.name("firstName")).sendKeys("Ece");
        driver.findElement(By.name("lastName")).sendKeys("Selenium");
        driver.findElement(By.name("email")).sendKeys("syn-stu-9801@synthetic.lms.local");
        new Select(driver.findElement(By.name("memberType"))).selectByValue("STUDENT");
        driver.findElement(By.name("department")).sendKeys("Computer Engineering");
        driver.findElement(By.cssSelector("main form[method='post'] button[type='submit']")).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")));

        Member created = memberRepository.findByMemberIdIgnoreCase("SYN-STU-9801").orElseThrow();
        driver.get(url("/admin/members/" + created.getId() + "/edit"));
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("form[action$='/suspend'] button[type='submit']"))).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert")));
        assertThat(memberRepository.findById(created.getId()).orElseThrow().getStatus()).isEqualTo(MemberStatus.SUSPENDED);

        driver.get(url("/admin/members/" + created.getId() + "/edit"));
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("form[action$='/reactivate'] button[type='submit']"))).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert")));
        assertThat(memberRepository.findById(created.getId()).orElseThrow().getStatus()).isEqualTo(MemberStatus.ACTIVE);
        slowMo();
    }

    @Test @Order(6)
    @DisplayName("ST-06 (UC-04 / LMS-006): Non-synthetic email is rejected during member registration")
    void st06CreateMemberInvalidEmailRejected() {
        loginAsLibrarian();
        driver.get(url("/admin/members/new"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("memberId"))).sendKeys("SYN-STU-9802");
        driver.findElement(By.name("firstName")).sendKeys("Bad");
        driver.findElement(By.name("lastName")).sendKeys("Email");
        driver.findElement(By.name("email")).sendKeys("real.user@gmail.com");
        new Select(driver.findElement(By.name("memberType"))).selectByValue("STUDENT");
        driver.findElement(By.name("department")).sendKeys("CS");
        driver.findElement(By.cssSelector("main form[method='post'] button[type='submit']")).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".field-error, .alert-error")));
        assertThat(memberRepository.existsByMemberIdIgnoreCase("SYN-STU-9802")).isFalse();
        slowMo();
    }

    @Test @Order(7)
    @DisplayName("ST-07 (UC-02 / LMS-003): Valid librarian login redirects to dashboard and logout clears session")
    void st07AuthLoginLogoutHappy() {
        loginAsLibrarian();
        assertThat(driver.getPageSource()).contains("syn-lib-0001");
        new LoginPage(driver, wait).signOut();
        assertThat(driver.getCurrentUrl()).contains("/login?logout");
        slowMo();
    }

    @Test @Order(8)
    @DisplayName("ST-08 (UC-02 / LMS-003): Wrong password shows generic error message")
    void st08AuthWrongPasswordRejected() {
        LoginPage login = new LoginPage(driver, wait);
        login.open(url(""));
        login.signIn("syn-lib-0001", "IncorrectPass!");
        wait.until(ExpectedConditions.urlContains("/login?error"));
        assertThat(driver.getPageSource()).contains("Invalid username or password");
        slowMo();
    }

    @Test @Order(9)
    @DisplayName("ST-09 (UC-05 / LMS-007): Desk checkout succeeds for eligible synthetic member and available copy")
    void st09DeskCheckoutHappy() {
        loginAsLibrarian();
        DeskPage desk = new DeskPage(driver, wait);
        desk.openCheckout(url(""));
        desk.previewCheckout("SYN-STU-9801", "LMS-COPY-99881");
        desk.confirmCheckout("SYN-STU-9801", "LMS-COPY-99881");
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-99881").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.LOANED);
        slowMo();
    }

    @Test @Order(10)
    @DisplayName("ST-10 (UC-05 / LMS-007): Desk checkout rejects referenceOnly book copy (BR-014)")
    void st10DeskCheckoutReferenceOnlyRejected() {
        Book refBook = bookRepository.findByReferenceOnly(true).get(0);
        BookCopy refCopy = bookCopyRepository.findByBookIsbn13(refBook.getIsbn13()).get(0);
        loginAsLibrarian();
        DeskPage desk = new DeskPage(driver, wait);
        desk.openCheckout(url(""));
        desk.previewCheckout("SYN-STU-9801", refCopy.getBarcode());
        assertThat(driver.getPageSource()).containsIgnoringCase("reference");
        slowMo();
    }

    @Test @Order(11)
    @DisplayName("ST-11 (UC-06 / LMS-010): Desk return restores active copy to AVAILABLE when no queue exists")
    void st11DeskReturnHappy() {
        loginAsLibrarian();
        DeskPage desk = new DeskPage(driver, wait);
        desk.openReturn(url(""));
        desk.previewReturn("LMS-COPY-99881");
        desk.confirmReturn();
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-99881").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
        slowMo();
    }

    @Test @Order(12)
    @DisplayName("ST-12 (UC-06 / LMS-010): Desk return rejects copy that is already AVAILABLE")
    void st12DeskReturnAvailableCopyRejected() {
        loginAsLibrarian();
        DeskPage desk = new DeskPage(driver, wait);
        desk.openReturn(url(""));
        desk.previewReturn("LMS-COPY-99881");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("main"), "cannot be returned"));
        slowMo();
    }

    @Test @Order(13)
    @DisplayName("ST-13 (UC-07 / LMS-014): Eligible member renews an active loan once (+30d to checkout + 60)")
    void st13LoanRenewalHappy() {
        // Check out LMS-COPY-99881 again to SYN-STU-9801 (fresh, unreserved, no fine)
        loginAsLibrarian();
        DeskPage desk = new DeskPage(driver, wait);
        desk.openCheckout(url(""));
        desk.previewCheckout("SYN-STU-9801", "LMS-COPY-99881");
        desk.confirmCheckout("SYN-STU-9801", "LMS-COPY-99881");
        new LoginPage(driver, wait).signOut();

        loginAsMember("SYN-STU-9801", "StudentPass2025!");
        Loan loan = loanRepository.findByBookCopyBarcodeAndStatus("LMS-COPY-99881", LoanStatus.ACTIVE).orElseThrow();
        var renewBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form[action$='/me/loans/" + loan.getLoanId() + "/renew'] button[type='submit']")));
        renewBtn.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(loanRepository.findByLoanId(loan.getLoanId()).orElseThrow().getRenewalCount()).isEqualTo(1);
        slowMo();
    }

    @Test @Order(14)
    @DisplayName("ST-14 (UC-07 / LMS-014): Second renewal is unavailable / rejected (BR-005)")
    void st14SecondRenewalBlocked() {
        loginAsMember("SYN-STU-9801", "StudentPass2025!");
        Loan loan = loanRepository.findByBookCopyBarcodeAndStatus("LMS-COPY-99881", LoanStatus.ACTIVE).orElseThrow();
        assertThat(driver.findElements(By.cssSelector("form[action$='/me/loans/" + loan.getLoanId() + "/renew']"))).isEmpty();
        assertThat(driver.getPageSource()).contains("Max 1 renewal used");
        slowMo();
    }

    @Test @Order(15)
    @DisplayName("ST-15 (UC-08 / LMS-017): Eligible member places FIFO reservation on fully loaned book and return promotes HOLD_READY")
    void st15ReservationAndReturnPromotionHappy() {
        // Reserve 9780134757599 (1 copy, currently LOANED to SYN-STU-9801) as a fresh member
        loginAsLibrarian();
        driver.get(url("/admin/members/new"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("memberId"))).sendKeys("SYN-STU-9803");
        driver.findElement(By.name("firstName")).sendKeys("Mert");
        driver.findElement(By.name("lastName")).sendKeys("Queue");
        driver.findElement(By.name("email")).sendKeys("syn-stu-9803@synthetic.lms.local");
        new Select(driver.findElement(By.name("memberType"))).selectByValue("STUDENT");
        driver.findElement(By.name("department")).sendKeys("CSE");
        driver.findElement(By.cssSelector("main form[method='post'] button[type='submit']")).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")));
        new LoginPage(driver, wait).signOut();

        loginAsMember("SYN-STU-9803", "StudentPass2025!");
        new CatalogPage(driver, wait).openBook(url(""), "9781999999001");
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form[action$='/me/reservations'] button[type='submit']"))).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")));
        new LoginPage(driver, wait).signOut();

        // Return copy -> Observer promotes SYN-STU-9803 reservation to READY + HOLD_READY notification
        loginAsLibrarian();
        DeskPage desk = new DeskPage(driver, wait);
        desk.openReturn(url(""));
        desk.previewReturn("LMS-COPY-99881");
        desk.confirmReturn();
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-99881").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.RESERVED);
        slowMo();
    }

    @Test @Order(16)
    @DisplayName("ST-16 (UC-08 / LMS-017): Placing reservation on book with AVAILABLE copy is not offered")
    void st16ReservationBlockedWhenCopyAvailable() {
        Book circBook = bookRepository.findByReferenceOnly(false).stream()
                .filter(b -> bookCopyRepository.countByBookIsbn13AndStatus(b.getIsbn13(), BookCopyStatus.AVAILABLE) > 0)
                .findFirst().orElseThrow();
        loginAsMember("SYN-STU-9801", "StudentPass2025!");
        new CatalogPage(driver, wait).openBook(url(""), circBook.getIsbn13());
        assertThat(driver.findElements(By.cssSelector("form[action$='/me/reservations']"))).isEmpty();
        slowMo();
    }

    @Test @Order(17)
    @DisplayName("ST-17 (UC-08 / LMS-012): Member sees HOLD_READY notification and cancels READY hold releasing copy to AVAILABLE")
    void st17NotificationAndCancelHoldHappy() {
        loginAsMember("SYN-STU-9803", "StudentPass2025!");
        AdminPages pages = new AdminPages(driver, wait);
        pages.openNotifications(url(""));
        assertThat(driver.getPageSource()).contains("HOLD_READY");

        pages.openMemberAccount(url(""));
        Reservation ready = reservationRepository.findByMemberMemberId("SYN-STU-9803").stream()
                .filter(r -> r.getStatus() == ReservationStatus.READY)
                .findFirst().orElseThrow();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form[action$='/me/reservations/" + ready.getReservationId() + "/cancel'] button[type='submit']"))).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-99881").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
        slowMo();
    }

    @Test @Order(18)
    @DisplayName("ST-18 (UC-08 / LMS-012): Librarian reservation console runs expiry check safely with zero errors")
    void st18DeskReservationsExpiryCheckHappy() {
        loginAsLibrarian();
        AdminPages pages = new AdminPages(driver, wait);
        pages.openReservations(url(""));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form[action$='/desk/reservations/expire'] button[type='submit']"))).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(driver.getPageSource()).contains("Hold expiry check complete");
        slowMo();
    }

    @Test @Order(19)
    @DisplayName("ST-19 (UC-09 / LMS-009, LMS-011): Librarian pays closed-loan UNPAID fine marking it PAID")
    void st19FinePaymentHappy() {
        Fine closedUnpaid = fineRepository.findAllWithDetails().stream()
                .filter(f -> f.getStatus() == FineStatus.UNPAID && f.getLoan().getStatus() != LoanStatus.ACTIVE)
                .findFirst().orElseThrow();
        loginAsLibrarian();
        driver.get(url("/desk/fines/" + closedUnpaid.getFineId() + "/settle"));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form[action$='/pay'] button[type='submit']"))).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(fineRepository.findByFineId(closedUnpaid.getFineId()).orElseThrow().getStatus())
                .isEqualTo(FineStatus.PAID);
        slowMo();
    }

    @Test @Order(20)
    @DisplayName("ST-20 (UC-09 / LMS-011): Active-loan UNPAID fine blocks settlement UI (BR-010)")
    void st20ActiveLoanFineSettlementBlocked() {
        Fine activeUnpaid = fineRepository.findAllWithDetails().stream()
                .filter(f -> f.getStatus() == FineStatus.UNPAID && f.getLoan().getStatus() == LoanStatus.ACTIVE)
                .findFirst().orElseThrow();
        loginAsLibrarian();
        driver.get(url("/desk/fines/" + activeUnpaid.getFineId() + "/settle"));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-error")));
        assertThat(driver.getPageSource()).contains("BR-010");
        assertThat(driver.findElements(By.cssSelector("form[action$='/pay']"))).isEmpty();
        slowMo();
    }

    @Test @Order(21)
    @DisplayName("ST-21 (UC-10 / LMS-013): Member self-service portal renders profile, loans, cooldowns, and fines")
    void st21MemberSelfServiceHappy() {
        loginAsMember("SYN-STU-9801", "StudentPass2025!");
        assertThat(driver.getPageSource()).contains("SYN-STU-9801");
        assertThat(driver.getPageSource()).contains("Active Loans");
        assertThat(driver.getPageSource()).contains("30-Day Post-Renewal Cooldowns");
        slowMo();
    }

    @Test @Order(22)
    @DisplayName("ST-22 (UC-10 / LMS-013): SUSPENDED member can view /me/account with suspension banner (BR-011)")
    void st22SuspendedMemberViewsAccountWithBanner() {
        Member suspended = memberRepository.findByStatus(MemberStatus.SUSPENDED).get(0);
        loginAsMember(suspended.getMemberId(), passwordFor(suspended));
        assertThat(driver.getPageSource()).contains("SUSPENDED");
        assertThat(driver.getPageSource()).contains("BR-011");
        slowMo();
    }

    @Test @Order(23)
    @DisplayName("ST-23 (UC-11 / LMS-015, LMS-021): Dashboard KPIs and overdue report agree identically on live unpaid total and count")
    void st23DashboardAndReportConsistent() {
        FineSummaryDto expected = fineSummaryService.summarizeAll();
        loginAsLibrarian();
        AdminPages pages = new AdminPages(driver, wait);
        pages.openDashboard(url(""));
        BigDecimal dashTotal = new BigDecimal(driver.findElement(By.cssSelector("[data-testid='kpi-unpaid-total']")).getText().trim());
        long dashCount = Long.parseLong(driver.findElement(By.cssSelector("[data-testid='kpi-unpaid-count']")).getText().trim());

        pages.openOverdueReport(url(""));
        BigDecimal reportTotal = new BigDecimal(driver.findElement(By.cssSelector("[data-testid='kpi-unpaid-total']")).getText().trim());
        long reportCount = Long.parseLong(driver.findElement(By.cssSelector("[data-testid='kpi-unpaid-count']")).getText().trim());

        assertThat(dashTotal).isEqualByComparingTo(reportTotal);
        assertThat(dashTotal).isEqualByComparingTo(expected.totalLiveUnpaidAmount());
        assertThat(dashCount).isEqualTo(reportCount).isEqualTo(expected.unpaidFineCount());
        slowMo();
    }

    @Test @Order(24)
    @DisplayName("ST-24 (UC-11 / LMS-015, LMS-021): ROLE_MEMBER is denied access (403) to dashboard and overdue report")
    void st24MemberDeniedAdminRoutes() {
        loginAsMember("SYN-STU-9801", "StudentPass2025!");
        driver.get(url("/admin/dashboard"));
        assertThat(driver.getPageSource()).contains("403");
        driver.get(url("/admin/reports/overdue"));
        assertThat(driver.getPageSource()).contains("403");
        slowMo();
    }

    @Test @Order(25)
    @DisplayName("ST-28 (UC-10 / LMS-013): Librarians cannot view the member self-service portal")
    void st28LibrarianDeniedMemberAccount() {
        loginAsLibrarian();
        driver.get(url("/me/account"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "403"));
        assertThat(driver.findElement(By.tagName("body")).getText())
                .doesNotContain("30-Day Post-Renewal Cooldowns");
        slowMo();
    }
}
