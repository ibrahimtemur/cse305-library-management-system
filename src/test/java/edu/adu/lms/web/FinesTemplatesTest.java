/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Offline CDN (NFR-004), CSE305 header, Thymeleaf precedence, and LMS-011 boundary checks for desk/overdue-fines.html (LMS-009).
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

class FinesTemplatesTest {

    private static final Path TEMPLATES_ROOT = Path.of("src/main/resources/templates");
    private static final Path STATIC_ROOT = Path.of("src/main/resources/static");
    private static final Pattern EXTERNAL_URL = Pattern.compile("(href|src|@import)\\s*[=(\"']+\\s*https?://", Pattern.CASE_INSENSITIVE);
    private static final Pattern SAME_TAG_IF_REPLACE = Pattern.compile("<[^>]*\\bth:if\\s*=[^>]*\\bth:replace\\s*=|<[^>]*\\bth:replace\\s*=[^>]*\\bth:if\\s*=", Pattern.DOTALL);
    private static final Pattern SETTLEMENT_POST = Pattern.compile("/desk/fines/[^\"']*(settle|pay|waive)", Pattern.CASE_INSENSITIVE);

    @Test
    @DisplayName("LMS-009 template desk/overdue-fines.html exists with mandatory 3-line CSE305 header")
    void finesTemplateExistsWithHeader() throws IOException {
        Path template = TEMPLATES_ROOT.resolve("desk/overdue-fines.html");
        assertThat(template).exists();
        String content = Files.readString(template, StandardCharsets.UTF_8);
        assertThat(content)
                .contains("Ibrahim Temur, Omer Faruk Kuş")
                .contains("231805033, 231805026")
                .contains("General Comments:");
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

    @Test
    @DisplayName("LMS-011: desk/fine-settle.html exists with CSE305 header and pay/waive actions; overdue-fines.html links to /settle")
    void sprint3SettlementTemplatesAndActionsPresent() throws IOException {
        Path settleTemplate = TEMPLATES_ROOT.resolve("desk/fine-settle.html");
        assertThat(settleTemplate).exists();
        String settleContent = Files.readString(settleTemplate, StandardCharsets.UTF_8);
        assertThat(settleContent)
                .contains("Ibrahim Temur, Omer Faruk Kuş")
                .contains("231805033, 231805026")
                .contains("General Comments:")
                .contains("/pay")
                .contains("/waive");

        Path ledgerTemplate = TEMPLATES_ROOT.resolve("desk/overdue-fines.html");
        String ledgerContent = Files.readString(ledgerTemplate, StandardCharsets.UTF_8);
        assertThat(SETTLEMENT_POST.matcher(ledgerContent).find()).isTrue();
        assertThat(ledgerContent).contains("/settle");
    }
}
