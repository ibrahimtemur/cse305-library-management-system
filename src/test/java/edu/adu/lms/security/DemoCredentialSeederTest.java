/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies OPEN-05 BCrypt startup demo credential seeding, idempotency, and frozen HW01 tables.
 */
package edu.adu.lms.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_auth_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class DemoCredentialSeederTest {

    private static final Pattern BCRYPT_PATTERN = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$.{53}$");
    private static final Set<String> RAW_DEMO_PASSWORDS = Set.of(
            "StaffPass2025!",
            "StudentPass2025!",
            "FacultyPass2025!",
            "AdminStaffPass2025!"
    );

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountCredentialRepository accountCredentialRepository;

    @Autowired
    private DemoCredentialSeeder demoCredentialSeeder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired(required = false)
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("NFR-008: Seed JSON files librarians.json and members.json contain zero password fields")
    void seedFilesContainNoPasswordFields() throws IOException {
        for (String file : List.of("librarians.json", "members.json")) {
            JsonNode array = objectMapper.readTree(Path.of("data/seed").resolve(file).toFile());
            assertThat(array.isArray()).isTrue();
            for (JsonNode node : array) {
                assertThat(node.has("password")).isFalse();
                assertThat(node.has("passwordHash")).isFalse();
                assertThat(node.has("secret")).isFalse();
            }
        }
    }

    @Test
    @DisplayName("AC-a & OPEN-05: Seeds 63 BCrypt-hashed credentials for 3 librarians and 60 members")
    void seedsBcryptCredentialsForAllSeededAccounts() {
        assertThat(passwordEncoder).isNotNull();
        List<AccountCredential> credentials = accountCredentialRepository.findAll();
        assertThat(credentials).hasSize(63);

        for (AccountCredential cred : credentials) {
            assertThat(cred.getPasswordHash()).matches(BCRYPT_PATTERN);
            assertThat(RAW_DEMO_PASSWORDS).doesNotContain(cred.getPasswordHash());
        }

        assertMatches("syn-lib-0001", "StaffPass2025!");
        assertMatches("SYN-STU-0001", "StudentPass2025!");
        assertMatches("SYN-STF-0002", "FacultyPass2025!");
        assertMatches("SYN-ADM-0001", "AdminStaffPass2025!");
        assertMatches("SYN-STU-0018", "StudentPass2025!");
    }

    @Test
    @DisplayName("OPEN-05: Credential seeding is idempotent and preserves existing BCrypt hashes")
    void credentialSeedingIsIdempotent() {
        String existingHash = accountCredentialRepository.findByPrincipalKey("syn-lib-0001")
                .orElseThrow()
                .getPasswordHash();

        int created = demoCredentialSeeder.seedMissingCredentials();

        assertThat(created).isZero();
        assertThat(accountCredentialRepository.count()).isEqualTo(63L);
        assertThat(accountCredentialRepository.findByPrincipalKey("syn-lib-0001")
                .orElseThrow()
                .getPasswordHash()).isEqualTo(existingHash);
    }

    @Test
    @DisplayName("OPEN-05: AccountCredential rejects plaintext values and HW01 tables remain free of password columns")
    void rejectsPlaintextAndPreservesHw01Tables() {
        assertThatThrownBy(() -> new AccountCredential("test-user", AccountType.MEMBER, "StudentPass2025!"))
                .isInstanceOf(IllegalArgumentException.class);

        List<String> librarianColumns = columnsOf("LIBRARIANS");
        List<String> memberColumns = columnsOf("MEMBERS");
        assertThat(librarianColumns).doesNotContain("PASSWORD", "PASSWORD_HASH");
        assertThat(memberColumns).doesNotContain("PASSWORD", "PASSWORD_HASH");
    }

    private void assertMatches(String principalKey, String rawPassword) {
        AccountCredential credential = accountCredentialRepository.findByPrincipalKey(principalKey)
                .orElseThrow(() -> new AssertionError("Missing credential for " + principalKey));
        assertThat(passwordEncoder.matches(rawPassword, credential.getPasswordHash())).isTrue();
    }

    private List<String> columnsOf(String tableName) {
        return jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME = ?",
                String.class,
                tableName
        );
    }
}
