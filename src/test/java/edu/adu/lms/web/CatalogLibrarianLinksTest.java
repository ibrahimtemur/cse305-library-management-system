/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc tests verifying librarian-only book/copy admin links appear on catalog pages for librarians only (LMS-005).
 */
package edu.adu.lms.web;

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
class CatalogLibrarianLinksTest {

    private static final String SEED_ISBN = "9780006172475";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("RBAC UI: ROLE_LIBRARIAN sees Add Book, Edit, Manage Copies, and Delete actions on catalog pages")
    @WithUserDetails("syn-lib-0001")
    void librarianSeesAdminLinksOnCatalogPages() throws Exception {
        mockMvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/admin/books/new")))
                .andExpect(content().string(containsString("Add New Book")));

        mockMvc.perform(get("/catalog/" + SEED_ISBN))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/admin/books/" + SEED_ISBN + "/edit")))
                .andExpect(content().string(containsString("/admin/books/" + SEED_ISBN + "/copies")))
                .andExpect(content().string(containsString("/admin/books/" + SEED_ISBN + "/delete")));
    }

    @Test
    @DisplayName("RBAC UI: ROLE_MEMBER does not see any /admin/books/ links or delete forms on catalog pages")
    @WithUserDetails("SYN-STU-0001")
    void memberDoesNotSeeAdminLinksOnCatalogPages() throws Exception {
        mockMvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/admin/books/"))));

        mockMvc.perform(get("/catalog/" + SEED_ISBN))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/admin/books/"))));
    }
}
