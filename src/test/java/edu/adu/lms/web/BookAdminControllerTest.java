/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc integration tests for BookAdminController CRUD, copy lifecycle, CSRF, and PRG flash flow (LMS-005).
 */
package edu.adu.lms.web;

import edu.adu.lms.admin.BookAdminService;
import edu.adu.lms.admin.BookForm;
import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.LoanRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_auth_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
@Transactional
class BookAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookAdminService bookAdminService;

    @Autowired
    private CopyLifecycleService copyLifecycleService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Test
    @DisplayName("AC-a & NFR-004: Librarian can open Add Book form without external CDNs and create a book via PRG")
    @WithUserDetails("syn-lib-0001")
    void createBookFormAndSubmitPrg() throws Exception {
        mockMvc.perform(get("/admin/books/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("_csrf")))
                .andExpect(content().string(not(containsString("cdn.tailwindcss.com"))))
                .andExpect(content().string(not(containsString("fonts.googleapis.com"))));

        mockMvc.perform(post("/admin/books")
                        .with(csrf())
                        .param("isbn13", "9789999999007")
                        .param("title", "TDD in Practice")
                        .param("authorsText", "Kent Beck")
                        .param("category", "Computer Science")
                        .param("referenceOnly", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/books/9789999999007/copies"))
                .andExpect(flash().attributeExists("flashSuccess"));

        assertThat(bookRepository.findByIsbn13("9789999999007"))
                .isPresent()
                .get()
                .satisfies(book -> {
                    assertThat(book.getTitle()).isEqualTo("TDD in Practice");
                    assertThat(book.isReferenceOnly()).isTrue();
                });
    }

    @Test
    @DisplayName("AC-a: Invalid or duplicate ISBN re-renders form with error message instead of redirecting")
    @WithUserDetails("syn-lib-0001")
    void invalidOrDuplicateIsbnReRendersForm() throws Exception {
        mockMvc.perform(post("/admin/books")
                        .with(csrf())
                        .param("isbn13", "9789999999008")
                        .param("title", "Bad Checksum Book")
                        .param("authorsText", "Test Author")
                        .param("category", "Computer Science"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Invalid ISBN-13")));
    }

    @Test
    @DisplayName("AC-a & AC-b: Librarian can edit a book and safe-delete only when no copies exist")
    @WithUserDetails("syn-lib-0001")
    void editAndSafeDeleteBook() throws Exception {
        createBook("9789999999014", "Original Title");

        mockMvc.perform(get("/admin/books/9789999999014/edit"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Original Title")))
                .andExpect(content().string(containsString("readonly")));

        mockMvc.perform(post("/admin/books/9789999999014")
                        .with(csrf())
                        .param("isbn13", "9789999999014")
                        .param("title", "Updated Title")
                        .param("authorsText", "Updated Author")
                        .param("category", "Engineering"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/catalog/9789999999014"))
                .andExpect(flash().attributeExists("flashSuccess"));

        assertThat(bookRepository.findByIsbn13("9789999999014").orElseThrow().getTitle())
                .isEqualTo("Updated Title");

        // Add copy -> delete rejected with flashError
        copyLifecycleService.registerCopy("9789999999014", "LMS-COPY-9701");
        mockMvc.perform(post("/admin/books/9789999999014/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/catalog/9789999999014"))
                .andExpect(flash().attributeExists("flashError"));
        assertThat(bookRepository.existsByIsbn13("9789999999014")).isTrue();

        // Copy-less book -> delete succeeds
        createBook("9789999999021", "Deletable Title");
        mockMvc.perform(post("/admin/books/9789999999021/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/catalog"))
                .andExpect(flash().attributeExists("flashSuccess"));
        assertThat(bookRepository.existsByIsbn13("9789999999021")).isFalse();
    }

    @Test
    @DisplayName("AC-c, AC-d & Security: Copy registration, manual lifecycle transitions, and server-side guard against LOANED/RESERVED")
    @WithUserDetails("syn-lib-0001")
    void copyManagementAndServerSideTransitionGuard() throws Exception {
        createBook("9789999999038", "Copy Management Title");

        mockMvc.perform(get("/admin/books/9789999999038/copies"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Copy Management Title")))
                .andExpect(content().string(not(containsString("cdn.tailwindcss.com"))))
                .andExpect(content().string(not(containsString("fonts.googleapis.com"))));

        mockMvc.perform(post("/admin/books/9789999999038/copies")
                        .with(csrf())
                        .param("barcode", "LMS-COPY-9801"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/books/9789999999038/copies"))
                .andExpect(flash().attributeExists("flashSuccess"));

        BookCopy copy = bookCopyRepository.findByBarcode("LMS-COPY-9801").orElseThrow();
        assertThat(copy.getStatus()).isEqualTo(BookCopyStatus.AVAILABLE);

        // Duplicate barcode rejected via flashError
        mockMvc.perform(post("/admin/books/9789999999038/copies")
                        .with(csrf())
                        .param("barcode", "LMS-COPY-9801"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/books/9789999999038/copies"))
                .andExpect(flash().attributeExists("flashError"));

        // Valid manual transition AVAILABLE -> MAINTENANCE
        mockMvc.perform(post("/admin/books/9789999999038/copies/LMS-COPY-9801/status")
                        .with(csrf())
                        .param("targetStatus", "MAINTENANCE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/books/9789999999038/copies"))
                .andExpect(flash().attributeExists("flashSuccess"));
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-9801").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.MAINTENANCE);

        // Crafted POST requesting targetStatus=LOANED is rejected server-side
        mockMvc.perform(post("/admin/books/9789999999038/copies/LMS-COPY-9801/status")
                        .with(csrf())
                        .param("targetStatus", "LOANED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/books/9789999999038/copies"))
                .andExpect(flash().attributeExists("flashError"));
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-9801").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.MAINTENANCE);

        // Crafted POST modifying a LOANED copy is rejected server-side
        copyLifecycleService.changeStatus("LMS-COPY-9801", BookCopyStatus.AVAILABLE);
        copyLifecycleService.changeStatus("LMS-COPY-9801", BookCopyStatus.LOANED);
        mockMvc.perform(post("/admin/books/9789999999038/copies/LMS-COPY-9801/status")
                        .with(csrf())
                        .param("targetStatus", "AVAILABLE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/books/9789999999038/copies"))
                .andExpect(flash().attributeExists("flashError"));
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-9801").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.LOANED);
    }

    @Test
    @DisplayName("Regression: REFERENCE ONLY badge renders only when referenceOnly=true across detail, copy management, and catalog")
    @WithUserDetails("syn-lib-0001")
    void referenceOnlyBadgeHiddenForCirculatingBooksAcrossViews() throws Exception {
        createBook("9789999999045", "Circulating Regression Title");

        for (String url : new String[]{
                "/catalog/9789999999045",
                "/admin/books/9789999999045/copies",
                "/catalog?q=9789999999045"
        }) {
            mockMvc.perform(get(url))
                    .andExpect(status().isOk())
                    .andExpect(content().string(not(containsString("REFERENCE ONLY"))));
        }

        for (String refUrl : new String[]{
                "/catalog/9780824722876",
                "/admin/books/9780824722876/copies",
                "/catalog?q=9780824722876"
        }) {
            mockMvc.perform(get(refUrl))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("REFERENCE ONLY")));
        }
    }

    @Test
    @DisplayName("REV-S1-001 (BR-017): Copy management locks LOST copies with closed LOST loans while allowing recovery on inventory-only LOST copies")
    @WithUserDetails("syn-lib-0001")
    void revS1001CopyManagementLocksLostCopyWithClosedLostLoan() throws Exception {
        Loan lostLoan = loanRepository.findByStatus(LoanStatus.LOST).stream().findFirst().orElseThrow();
        BookCopy lostCopy = lostLoan.getBookCopy();
        String isbn13 = lostCopy.getBook().getIsbn13();
        String barcode = lostCopy.getBarcode();

        mockMvc.perform(get("/admin/books/" + isbn13 + "/copies"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Locked to Closed LOST Loan (BR-017)")))
                .andExpect(content().string(not(containsString(
                        "/admin/books/" + isbn13 + "/copies/" + barcode + "/status"))));

        mockMvc.perform(post("/admin/books/" + isbn13 + "/copies/" + barcode + "/status")
                        .with(csrf())
                        .param("targetStatus", "AVAILABLE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/books/" + isbn13 + "/copies"))
                .andExpect(flash().attributeExists("flashError"));

        assertThat(bookCopyRepository.findByBarcode(barcode).orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.LOST);

        createBook("9789999999052", "Inventory Lost Copy Book");
        copyLifecycleService.registerCopy("9789999999052", "LMS-COPY-9850");
        copyLifecycleService.changeStatusManually("9789999999052", "LMS-COPY-9850", BookCopyStatus.LOST);

        mockMvc.perform(get("/admin/books/9789999999052/copies"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mark Available")));

        mockMvc.perform(post("/admin/books/9789999999052/copies/LMS-COPY-9850/status")
                        .with(csrf())
                        .param("targetStatus", "AVAILABLE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/books/9789999999052/copies"))
                .andExpect(flash().attributeExists("flashSuccess"));

        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-9850").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
    }

    @Test
    @DisplayName("REV-S1-002: Oversized author or subject (> 128 chars) returns form validation errors instead of HTTP 500")
    @WithUserDetails("syn-lib-0001")
    void revS1002OversizedAuthorOrSubjectReturnsFormValidationErrors() throws Exception {
        mockMvc.perform(post("/admin/books")
                        .with(csrf())
                        .param("isbn13", "9789999999069")
                        .param("title", "Oversized Metadata Book")
                        .param("authorsText", "A".repeat(129))
                        .param("subjectsText", "S".repeat(129))
                        .param("category", "Computer Science"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Each author name must not exceed 128 characters.")))
                .andExpect(content().string(containsString("Each subject must not exceed 128 characters.")));

        assertThat(bookRepository.existsByIsbn13("9789999999069")).isFalse();

        createBook("9789999999069", "Original Saved Title");

        mockMvc.perform(post("/admin/books/9789999999069")
                        .with(csrf())
                        .param("isbn13", "9789999999069")
                        .param("title", "Attempted Update")
                        .param("authorsText", "Valid Author, " + "B".repeat(129))
                        .param("subjectsText", "Valid Subject, " + "T".repeat(129))
                        .param("category", "Computer Science"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Each author name must not exceed 128 characters.")))
                .andExpect(content().string(containsString("Each subject must not exceed 128 characters.")));

        assertThat(bookRepository.findByIsbn13("9789999999069").orElseThrow().getTitle())
                .isEqualTo("Original Saved Title");
    }

    @Test
    @DisplayName("Security: Missing CSRF token on POST /admin/books is rejected with 403 Forbidden")
    @WithUserDetails("syn-lib-0001")
    void missingCsrfIsRejected() throws Exception {
        mockMvc.perform(post("/admin/books")
                        .param("isbn13", "9789999999045")
                        .param("title", "No CSRF")
                        .param("authorsText", "Author")
                        .param("category", "History"))
                .andExpect(status().isForbidden());
    }

    private void createBook(String isbn13, String title) {
        BookForm form = new BookForm();
        form.setIsbn13(isbn13);
        form.setTitle(title);
        form.setAuthorsText("Test Author");
        form.setCategory("Computer Science");
        bookAdminService.create(form);
    }
}
