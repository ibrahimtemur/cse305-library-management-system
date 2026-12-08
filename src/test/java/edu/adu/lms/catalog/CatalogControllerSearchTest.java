/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc integration tests for GET /catalog covering Seed v2 search, filters, pagination, empty state, and offline compliance.
 */
package edu.adu.lms.catalog;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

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
class CatalogControllerSearchTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("AC-a & NFR-004: Catalog list loads 782 titles, 1,706 copies, 11 categories offline with zero external CDNs")
    @WithUserDetails("SYN-STU-0001")
    void defaultCatalogPageShowsSeedTotalsAndNoExternalCdn() throws Exception {
        mockMvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Library Catalog")))
                .andExpect(content().string(containsString("782")))
                .andExpect(content().string(containsString("1,706")))
                .andExpect(content().string(containsString("11 Categories")))
                .andExpect(content().string(containsString("Showing 1–10 of 782")))
                .andExpect(content().string(not(containsString("fonts.googleapis.com"))))
                .andExpect(content().string(not(containsString("cdn.tailwindcss.com"))));
    }

    @Test
    @DisplayName("AC-a: Case-insensitive partial search matches title, author, and ISBN-13")
    @WithUserDetails("SYN-STU-0001")
    void searchByTitleAuthorAndIsbn() throws Exception {
        mockMvc.perform(get("/catalog").param("q", "navarone"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("The guns of Navarone")))
                .andExpect(content().string(containsString("9780006172475")));

        mockMvc.perform(get("/catalog").param("q", "kemal"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("İnce Memed")))
                .andExpect(content().string(containsString("Yaşar Kemal")));

        mockMvc.perform(get("/catalog").param("q", "08247228"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Encyclopedia of Computer Science and Technology")))
                .andExpect(content().string(containsString("9780824722876")));
    }

    @Test
    @DisplayName("AC-a: Category and availability filters narrow results accurately")
    @WithUserDetails("syn-lib-0001")
    void categoryAndAvailabilityFiltersWork() throws Exception {
        mockMvc.perform(get("/catalog").param("availability", "REFERENCE_ONLY"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Showing 1–3 of 3")))
                .andExpect(content().string(containsString("9780717261680")))
                .andExpect(content().string(containsString("9780824722876")))
                .andExpect(content().string(containsString("9781560917540")));

        mockMvc.perform(get("/catalog").param("availability", "AVAILABLE_ONLY"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Showing 1–10 of 762")));

        mockMvc.perform(get("/catalog")
                        .param("category", "History")
                        .param("availability", "REFERENCE_ONLY"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Showing 1–1 of 1")))
                .andExpect(content().string(containsString("World War II")));
    }

    @Test
    @DisplayName("AC-a: Pagination updates slice bounds and preserves active query parameters")
    @WithUserDetails("SYN-STU-0001")
    void paginationPreservesFilterParameters() throws Exception {
        mockMvc.perform(get("/catalog")
                        .param("category", "Computer Science")
                        .param("page", "1")
                        .param("size", "25"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Showing 26–50 of")))
                .andExpect(content().string(containsString("category=Computer%20Science")))
                .andExpect(content().string(containsString("size=25")));
    }

    @Test
    @DisplayName("AC-d: Unmatched query renders friendly empty-state message")
    @WithUserDetails("SYN-STU-0001")
    void unmatchedQueryShowsEmptyState() throws Exception {
        mockMvc.perform(get("/catalog").param("q", "zzznomatchbook99999"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No books matched your search")))
                .andExpect(content().string(containsString("Reset Filters")));
    }
}
