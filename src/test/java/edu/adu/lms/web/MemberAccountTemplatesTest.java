/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Offline CDN (NFR-004), CSE305 header, Thymeleaf precedence, and Sprint 3 boundary checks for LMS-013 templates.
 */
package edu.adu.lms.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class MemberAccountTemplatesTest {

    private static final Path TEMPLATES_ROOT = Path.of("src/main/resources/templates");
    private static final Path STATIC_ROOT = Path.of("src/main/resources/static");
    private static final Pattern EXTERNAL_URL = Pattern.compile("(href|src|@import)\\s*[=(\"']+\\s*https?://", Pattern.CASE_INSENSITIVE);
    private static final Pattern SAME_TAG_IF_REPLACE = Pattern.compile(
            "<[^>]*\\bth:if\\s*=[^>]*\\bth:replace\\s*=|<[^>]*\\bth:replace\\s*=[^>]*\\bth:if\\s*=",
            Pattern.DOTALL
    );
    private static final Pattern SPRINT3_MUTATION_ACTION = Pattern.compile(
            "th:action\\s*=\\s*\"[^\"]*(renew|cancel|settle|pay|waive|lost)[^\"]*\"",
            Pattern.CASE_INSENSITIVE
    );

    @Test
    @DisplayName("LMS-013 templates exist with mandatory 3-line CSE305 headers")
    void accountTemplatesExistWithHeaders() throws IOException {
        List<Path> required = List.of(
                TEMPLATES_ROOT.resolve("member/account.html"),
                TEMPLATES_ROOT.resolve("admin/member-detail.html"),
                TEMPLATES_ROOT.resolve("fragments/account-sections.html")
        );

        for (Path template : required) {
            assertThat(template).as("Expected template %s", template).exists();
            String content = Files.readString(template, StandardCharsets.UTF_8);
            assertThat(content)
                    .contains("Ibrahim Temur, Omer Faruk Kuş")
                    .contains("231805033, 231805026")
                    .contains("General Comments:");
            assertThat(SPRINT3_MUTATION_ACTION.matcher(content).find())
                    .as("No Sprint 3 mutation form allowed in %s", template)
                    .isFalse();
        }
    }

    @Test
    @DisplayName("NFR-004: Zero external CDN URLs exist in templates/** or static/**")
    void zeroExternalCdnUrls() throws IOException {
        List<String> hits = new ArrayList<>();
        for (Path root : List.of(TEMPLATES_ROOT, STATIC_ROOT)) {
            if (!Files.exists(root)) {
                continue;
            }
            try (Stream<Path> walk = Files.walk(root)) {
                for (Path file : walk.filter(Files::isRegularFile).toList()) {
                    String content = Files.readString(file, StandardCharsets.UTF_8);
                    if (EXTERNAL_URL.matcher(content).find()) {
                        hits.add(file.toString());
                    }
                }
            }
        }
        assertThat(hits).isEmpty();
    }

    @Test
    @DisplayName("Thymeleaf regression: Zero same-tag th:if + th:replace occurrences across all templates")
    void zeroSameTagIfAndReplace() throws IOException {
        List<String> hits = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(TEMPLATES_ROOT)) {
            for (Path file : walk.filter(p -> p.toString().endsWith(".html")).toList()) {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                if (SAME_TAG_IF_REPLACE.matcher(content).find()) {
                    hits.add(file.toString());
                }
            }
        }
        assertThat(hits).isEmpty();
    }
}
