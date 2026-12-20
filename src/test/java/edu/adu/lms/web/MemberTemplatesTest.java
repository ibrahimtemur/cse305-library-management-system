/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Offline CDN (NFR-004) and Thymeleaf th:if+th:replace precedence checks for member templates (LMS-006).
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

class MemberTemplatesTest {

    private static final Path TEMPLATES_ROOT = Path.of("src/main/resources/templates");
    private static final Path STATIC_ROOT = Path.of("src/main/resources/static");
    private static final Pattern EXTERNAL_URL = Pattern.compile("(href|src|@import)\\s*[=(\"']+\\s*https?://", Pattern.CASE_INSENSITIVE);
    private static final Pattern SAME_TAG_IF_REPLACE = Pattern.compile("<[^>]*\\bth:if\\s*=[^>]*\\bth:replace\\s*=|<[^>]*\\bth:replace\\s*=[^>]*\\bth:if\\s*=", Pattern.DOTALL);

    @Test
    @DisplayName("LMS-006 templates member-list.html and member-form.html exist")
    void memberTemplatesExist() {
        assertThat(TEMPLATES_ROOT.resolve("admin/member-list.html")).exists();
        assertThat(TEMPLATES_ROOT.resolve("admin/member-form.html")).exists();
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
