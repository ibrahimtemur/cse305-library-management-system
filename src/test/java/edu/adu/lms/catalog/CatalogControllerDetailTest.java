/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc integration tests for GET /catalog/{isbn13} covering bibliographic detail, 5 copy statuses, BR-014 banner, and 404.
 */
package edu.adu.lms.catalog;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_auth_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class CatalogControllerDetailTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Test
    @DisplayName("AC-b: Circulating book detail renders bibliographic metadata and omits reference-only banner")
    @WithUserDetails("SYN-STU-0001")
    void circulatingBookDetailRendersMetadataWithoutReferenceBanner() throws Exception {
        mockMvc.perform(get("/catalog/9780006172475"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("The guns of Navarone")))
                .andExpect(content().string(containsString("Alistair MacLean")))
                .andExpect(content().string(containsString("9780006172475")))
                .andExpect(content().string(containsString("Fontana")))
                .andExpect(content().string(containsString("1957")))
                .andExpect(content().string(containsString("History")))
                .andExpect(content().string(containsString("318")))
                .andExpect(content().string(containsString("LMS-COPY-")))
                .andExpect(content().string(not(containsString("REFERENCE ONLY - NOT FOR LOAN"))));
    }

    @Test
    @DisplayName("AC-b: Book detail renders all five copy statuses (AVAILABLE, LOANED, RESERVED, MAINTENANCE, LOST)")
    @WithUserDetails("syn-lib-0001")
    @Transactional
    void bookDetailRendersAllFiveCopyStatuses() throws Exception {
        Book syntheticBook = bookRepository.saveAndFlush(new Book(
                "9789999999001", "Five-Status Verification Title", "Rollback Fixture",
                List.of("Synthetic Author"), "ADU Test Press", 2024,
                "Software Engineering", List.of("Testing"), 128, null, null, "/works/OL999", false
        ));
        bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-TEST-1", syntheticBook, BookCopyStatus.AVAILABLE));
        bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-TEST-2", syntheticBook, BookCopyStatus.LOANED));
        bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-TEST-3", syntheticBook, BookCopyStatus.RESERVED));
        bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-TEST-4", syntheticBook, BookCopyStatus.MAINTENANCE));
        bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-TEST-5", syntheticBook, BookCopyStatus.LOST));

        mockMvc.perform(get("/catalog/9789999999001"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("LMS-COPY-TEST-1")))
                .andExpect(content().string(containsString("LMS-COPY-TEST-2")))
                .andExpect(content().string(containsString("LMS-COPY-TEST-3")))
                .andExpect(content().string(containsString("LMS-COPY-TEST-4")))
                .andExpect(content().string(containsString("LMS-COPY-TEST-5")))
                .andExpect(content().string(containsString("AVAILABLE")))
                .andExpect(content().string(containsString("LOANED")))
                .andExpect(content().string(containsString("RESERVED")))
                .andExpect(content().string(containsString("MAINTENANCE")))
                .andExpect(content().string(containsString("LOST")));
    }

    @Test
    @DisplayName("AC-c: Reference-only books display the BR-014 REFERENCE ONLY - NOT FOR LOAN banner")
    @WithUserDetails("SYN-STU-0001")
    void referenceOnlyBooksShowBanner() throws Exception {
        for (String refIsbn : new String[]{"9780717261680", "9780824722876", "9781560917540"}) {
            mockMvc.perform(get("/catalog/" + refIsbn))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("REFERENCE ONLY - NOT FOR LOAN")));
        }
    }

    @Test
    @DisplayName("404: Unknown or invalid ISBN-13 returns HTTP 404 Not Found")
    @WithUserDetails("SYN-STU-0001")
    void unknownIsbnReturnsNotFound() throws Exception {
        mockMvc.perform(get("/catalog/9999999999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/catalog/invalid-isbn"))
                .andExpect(status().isNotFound());
    }
}
