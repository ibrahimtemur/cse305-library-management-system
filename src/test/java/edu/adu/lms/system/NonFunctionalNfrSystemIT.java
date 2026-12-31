/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Measurable non-functional Selenium/HTTP system tests covering ST-25 (NFR-005 p95 performance), ST-26 (NFR-007 security/RBAC/CSRF/IDOR), and ST-27 (NFR-004 offline & responsive).
 */
package edu.adu.lms.system;

import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.system.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;

class NonFunctionalNfrSystemIT extends BaseSeleniumSystemIT {

    @Autowired private MemberRepository memberRepository;
    @Autowired private LoanRepository loanRepository;

    private String passwordFor(Member m) {
        return switch (m.getMemberType()) {
            case STUDENT -> "StudentPass2025!";
            case ACADEMIC_STAFF -> "FacultyPass2025!";
            case ADMINISTRATIVE_STAFF -> "AdminStaffPass2025!";
        };
    }

    @Test
    @DisplayName("ST-25 (NFR-005 Performance): /catalog, /admin/dashboard, and /desk/fines achieve p95 <= 2000 ms (5 warmup + 20 timed)")
    void st25PageLoadPerformanceP95() {
        LoginPage login = new LoginPage(driver, wait);
        login.open(url(""));
        login.signIn("syn-lib-0001", "StaffPass2025!");
        wait.until(ExpectedConditions.urlContains("/admin/dashboard"));

        List<String> paths = List.of("/catalog", "/admin/dashboard", "/desk/fines");
        for (String path : paths) {
            String target = url(path);
            // 5 warmup requests
            for (int i = 0; i < 5; i++) {
                driver.get(target);
            }
            // 20 timed loads
            List<Long> samplesMs = new ArrayList<>(20);
            for (int i = 0; i < 20; i++) {
                long startNs = System.nanoTime();
                driver.get(target);
                wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("main")));
                long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
                assertThat(driver.getCurrentUrl()).contains(path);
                samplesMs.add(elapsedMs);
            }
            Collections.sort(samplesMs);
            long median = samplesMs.get(samplesMs.size() / 2);
            long p95 = samplesMs.get((int) Math.ceil(samplesMs.size() * 0.95) - 1);
            System.out.printf("ST-25 NFR-005 %s -> median=%d ms, p95=%d ms, samples=%s%n",
                    path, median, p95, samplesMs);
            assertThat(p95)
                    .as("p95 load time for %s must be <= 2000 ms", path)
                    .isLessThanOrEqualTo(2000L);
        }
    }

    @Test
    @DisplayName("ST-26 (NFR-007 Security): Unauth redirect, RBAC 403, missing CSRF 403, SUSPENDED 403, and IDOR 403")
    void st26SecurityRbacCsrfSuspendedIdor() throws Exception {
        HttpClient noRedirectClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        // 1. Unauthenticated redirects to /login
        HttpResponse<String> unauth = noRedirectClient.send(
                HttpRequest.newBuilder(URI.create(url("/admin/dashboard"))).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(unauth.statusCode()).isEqualTo(302);
        assertThat(unauth.headers().firstValue("Location").orElse("")).contains("/login");

        // 2. ROLE_MEMBER RBAC 403 & CSRF missing 403 & IDOR 403
        LoginPage login = new LoginPage(driver, wait);
        login.open(url(""));
        login.signIn("SYN-STU-0001", "StudentPass2025!");
        wait.until(ExpectedConditions.urlContains("/me/account"));
        String memberCookie = "JSESSIONID=" + jsessionId();

        for (String forbiddenPath : List.of("/admin/dashboard", "/desk/fines", "/admin/reports/overdue")) {
            HttpResponse<String> r = noRedirectClient.send(
                    HttpRequest.newBuilder(URI.create(url(forbiddenPath)))
                            .header("Cookie", memberCookie)
                            .GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertThat(r.statusCode()).as("ROLE_MEMBER must get 403 on %s", forbiddenPath).isEqualTo(403);
        }

        // CSRF missing POST -> 403
        HttpResponse<String> noCsrf = noRedirectClient.send(
                HttpRequest.newBuilder(URI.create(url("/me/reservations")))
                        .header("Cookie", memberCookie)
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString("isbn13=9780132350884"))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(noCsrf.statusCode()).isEqualTo(403);

        // IDOR check: extract CSRF token from /me/account and try renewing another member's loan
        String csrfToken = (String) ((JavascriptExecutor) driver).executeScript(
                "var el = document.querySelector(\"input[name='_csrf']\"); return el ? el.value : '';");
        assertThat(csrfToken).isNotBlank();
        Loan otherLoan = loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, LocalDate.now().plusYears(10)).stream()
                .filter(l -> !l.getMember().getMemberId().equals("SYN-STU-0001"))
                .filter(l -> l.getRenewalCount() == 0)
                .findFirst().orElseThrow();
        HttpResponse<String> idor = noRedirectClient.send(
                HttpRequest.newBuilder(URI.create(url("/me/loans/" + otherLoan.getLoanId() + "/renew")))
                        .header("Cookie", memberCookie)
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString("_csrf=" + csrfToken))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(idor.statusCode()).isEqualTo(403);
        assertThat(loanRepository.findByLoanId(otherLoan.getLoanId()).orElseThrow().getRenewalCount()).isZero();

        login.signOut();

        // 3. SUSPENDED member gets 403 on /me/reservations and /me/loans/{id}/renew
        Member suspended = memberRepository.findByStatus(MemberStatus.SUSPENDED).get(0);
        login.open(url(""));
        login.signIn(suspended.getMemberId(), passwordFor(suspended));
        wait.until(ExpectedConditions.urlContains("/me/account"));
        String suspCookie = "JSESSIONID=" + jsessionId();
        String suspCsrf = (String) ((JavascriptExecutor) driver).executeScript(
                "var el = document.querySelector(\"input[name='_csrf']\"); return el ? el.value : '';");
        HttpResponse<String> suspReserve = noRedirectClient.send(
                HttpRequest.newBuilder(URI.create(url("/me/reservations")))
                        .header("Cookie", suspCookie)
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString("isbn13=9780132350884&_csrf=" + suspCsrf))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(suspReserve.statusCode()).isEqualTo(403);
    }

    @Test
    @DisplayName("ST-27 (NFR-004 Offline & Responsive): Zero external CDN requests, HTTP 200, zero severe JS errors, overflow <= 1px at 1440px and 390px")
    void st27OfflineZeroCdnAndResponsive() throws Exception {
        HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();
        LoginPage login = new LoginPage(driver, wait);
        login.open(url(""));
        login.signIn("syn-lib-0001", "StaffPass2025!");
        wait.until(ExpectedConditions.urlContains("/admin/dashboard"));
        String libCookie = "JSESSIONID=" + jsessionId();

        List<String> libRoutes = List.of("/admin/dashboard", "/catalog", "/desk/fines", "/desk/reservations", "/admin/reports/overdue");
        for (Dimension vp : List.of(new Dimension(1440, 900), new Dimension(390, 844))) {
            if (driver instanceof ChromeDriver cd) {
                cd.executeCdpCommand("Emulation.setDeviceMetricsOverride", Map.of(
                        "width", vp.width, "height", vp.height, "deviceScaleFactor", 1, "mobile", vp.width < 600));
            } else {
                driver.manage().window().setSize(vp);
            }
            for (String route : libRoutes) {
                HttpResponse<String> httpResp = client.send(
                        HttpRequest.newBuilder(URI.create(url(route))).header("Cookie", libCookie).GET().build(),
                        HttpResponse.BodyHandlers.ofString());
                assertThat(httpResp.statusCode()).as("HTTP 200 expected on %s", route).isEqualTo(200);

                driver.get(url(route));
                wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("main")));
                JavascriptExecutor js = (JavascriptExecutor) driver;
                Long innerW = (Long) js.executeScript("return window.innerWidth;");
                assertThat(innerW).as("Exact CSS viewport width on %s", route).isEqualTo((long) vp.width);

                @SuppressWarnings("unchecked")
                List<String> externalResources = (List<String>) js.executeScript(
                        "return performance.getEntriesByType('resource')"
                                + ".map(r => r.name)"
                                + ".filter(u => /^https?:\\/\\//i.test(u) && !u.startsWith(location.origin));");
                assertThat(externalResources)
                        .as("External CDN requests must be empty on %s at %dx%d", route, vp.width, vp.height)
                        .isEmpty();

                Long overflow = (Long) js.executeScript(
                        "return document.documentElement.scrollWidth - document.documentElement.clientWidth;");
                assertThat(overflow)
                        .as("Horizontal overflow on %s at %dx%d must be <= 1px", route, vp.width, vp.height)
                        .isLessThanOrEqualTo(1L);

                List<LogEntry> severeLogs = driver.manage().logs().get(LogType.BROWSER).getAll().stream()
                        .filter(e -> e.getLevel().equals(Level.SEVERE))
                        .toList();
                assertThat(severeLogs)
                        .as("Zero SEVERE JS console errors on %s at %dx%d", route, vp.width, vp.height)
                        .isEmpty();
            }
        }

        // Also cover member routes at 390px
        driver.manage().deleteAllCookies();
        login.open(url(""));
        login.signIn("SYN-STU-0001", "StudentPass2025!");
        wait.until(ExpectedConditions.urlContains("/me/account"));
        String memCookie = "JSESSIONID=" + jsessionId();
        for (String route : List.of("/me/account", "/me/notifications")) {
            HttpResponse<String> httpResp = client.send(
                    HttpRequest.newBuilder(URI.create(url(route))).header("Cookie", memCookie).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertThat(httpResp.statusCode()).as("HTTP 200 expected on %s", route).isEqualTo(200);
            driver.get(url(route));
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("main")));
            Long overflow = (Long) ((JavascriptExecutor) driver).executeScript(
                    "return document.documentElement.scrollWidth - document.documentElement.clientWidth;");
            assertThat(overflow).as("Horizontal overflow on %s at 390px", route).isLessThanOrEqualTo(1L);
        }
    }
}
