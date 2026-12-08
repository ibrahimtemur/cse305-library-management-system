/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: RBAC integration tests for /catalog and /catalog/{isbn13} across ROLE_GUEST, ROLE_MEMBER, and ROLE_LIBRARIAN.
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_auth_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class CatalogAccessControlTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("RBAC: Unauthenticated ROLE_GUEST is redirected to /login for /catalog and /catalog/{isbn13}")
    void guestRedirectedToLogin() throws Exception {
        for (String url : new String[]{"/catalog", "/catalog?q=java", "/catalog/9780824722876"}) {
            mockMvc.perform(get(url))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }
    }

    @Test
    @DisplayName("RBAC: ROLE_MEMBER renders member top-navbar shell without librarian sidebar on catalog and detail")
    @WithUserDetails("SYN-STU-0001")
    void memberUsesNavbarShell() throws Exception {
        mockMvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("My Account")))
                .andExpect(content().string(not(containsString("Librarian Navigation"))));

        mockMvc.perform(get("/catalog/9780824722876"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("REFERENCE ONLY - NOT FOR LOAN")))
                .andExpect(content().string(not(containsString("Librarian Navigation"))));
    }

    @Test
    @DisplayName("RBAC: ROLE_LIBRARIAN renders librarian sidebar shell on catalog and detail")
    @WithUserDetails("syn-lib-0001")
    void librarianUsesSidebarShell() throws Exception {
        mockMvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Librarian Navigation")));

        mockMvc.perform(get("/catalog/9780824722876"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Librarian Navigation")));
    }
}
