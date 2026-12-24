/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Real HTTP and template tests for ACT-S2-03 custom offline error page (REV-S1-007) and 390px mobile navbar CSS rules.
 */
package edu.adu.lms.web;

import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "lms.seed.enabled=true",
                "lms.seed.location=data/seed",
                "lms.auth.demo.enabled=true",
                "spring.datasource.url=jdbc:h2:mem:lms_custom_error_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
        }
)
@AutoConfigureMockMvc
class CustomErrorPageTest {

    private static final Pattern CSRF_INPUT = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"");
    private static final Pattern EXTERNAL_URL = Pattern.compile("(href|src|@import)\\s*[=(\"']+\\s*https?://", Pattern.CASE_INSENSITIVE);
    private static final Pattern SAME_TAG_IF_REPLACE = Pattern.compile(
            "<[^>]*\\bth:if\\s*=[^>]*\\bth:replace\\s*=|<[^>]*\\bth:replace\\s*=[^>]*\\bth:if\\s*=",
            Pattern.DOTALL
    );

    @LocalServerPort
    private int port;

    @Autowired
    private MockMvc mockMvc;

    private String loginAndGetCookie(HttpClient client, String username, String password) throws Exception {
        HttpRequest getLogin = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/login"))
                .GET()
                .build();
        HttpResponse<String> loginPage = client.send(getLogin, HttpResponse.BodyHandlers.ofString());
        Matcher matcher = CSRF_INPUT.matcher(loginPage.body());
        assertThat(matcher.find()).as("CSRF token on /login").isTrue();
        String csrf = matcher.group(1);

        String preCookie = extractCookieHeader(loginPage.headers().allValues("set-cookie"));
        String form = "_csrf=" + enc(csrf)
                + "&username=" + enc(username)
                + "&password=" + enc(password);

        HttpRequest postLogin = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Cookie", preCookie)
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        HttpResponse<String> loginResult = client.send(postLogin, HttpResponse.BodyHandlers.ofString());
        assertThat(loginResult.statusCode()).isEqualTo(302);
        String authCookie = extractCookieHeader(loginResult.headers().allValues("set-cookie"));
        return authCookie.isBlank() ? preCookie : authCookie;
    }

    private static String extractCookieHeader(List<String> setCookies) {
        return setCookies.stream()
                .map(c -> c.split(";", 2)[0])
                .filter(c -> c.startsWith("JSESSIONID="))
                .findFirst()
                .orElse("");
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("ACT-S2-03: anonymous 404 /error renders custom offline ADU LMS page without SpEL error on null principal")
    void anonymous404RendersCustomErrorPage() throws Exception {
        mockMvc.perform(get("/error")
                        .accept(MediaType.TEXT_HTML)
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 404)
                        .requestAttr(RequestDispatcher.ERROR_REQUEST_URI, "/nonexistent-test-404"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("404")))
                .andExpect(content().string(containsString("ADU")))
                .andExpect(content().string(containsString("/login")))
                .andExpect(content().string(not(containsString("Whitelabel Error Page"))))
                .andExpect(content().string(not(containsString("java.lang."))));
    }

    @Test
    @DisplayName("ACT-S2-03: real HTTP 403 for ROLE_MEMBER renders custom offline ADU LMS error page")
    void member403RendersCustomErrorPage() throws Exception {
        HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();
        String cookie = loginAndGetCookie(client, "SYN-STU-0018", "StudentPass2025!");

        HttpRequest req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/admin/members/1"))
                .header("Accept", "text/html")
                .header("Cookie", cookie)
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        assertThat(resp.statusCode()).isEqualTo(403);
        assertThat(resp.body())
                .contains("403")
                .contains("Access Denied")
                .contains("/me/account")
                .doesNotContain("Whitelabel Error Page")
                .doesNotContain("java.lang.");
    }

    @Test
    @DisplayName("ACT-S2-03: real HTTP 404 for ROLE_LIBRARIAN renders custom offline ADU LMS error page")
    void librarian404RendersCustomErrorPage() throws Exception {
        HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();
        String cookie = loginAndGetCookie(client, "syn-lib-0001", "StaffPass2025!");

        HttpRequest req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/admin/members/999999"))
                .header("Accept", "text/html")
                .header("Cookie", cookie)
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        assertThat(resp.statusCode()).isEqualTo(404);
        assertThat(resp.body())
                .contains("404")
                .contains("Not Found")
                .contains("/admin/dashboard")
                .doesNotContain("Whitelabel Error Page")
                .doesNotContain("java.lang.");
    }

    @Test
    @DisplayName("ACT-S2-03: error.html, application.properties, and mobile navbar CSS satisfy offline and 390px hygiene rules")
    void errorTemplateConfigAndMobileNavbarCssHygiene() throws IOException {
        Path errorTpl = Path.of("src/main/resources/templates/error.html");
        assertThat(errorTpl).exists();
        String tplContent = Files.readString(errorTpl, StandardCharsets.UTF_8);
        assertThat(tplContent)
                .contains("Ibrahim Temur, Omer Faruk Kuş")
                .contains("231805033, 231805026")
                .contains("General Comments:")
                .doesNotContain("${principal");
        assertThat(EXTERNAL_URL.matcher(tplContent).find()).isFalse();
        assertThat(SAME_TAG_IF_REPLACE.matcher(tplContent).find()).isFalse();

        String props = Files.readString(Path.of("src/main/resources/application.properties"), StandardCharsets.UTF_8);
        assertThat(props)
                .contains("server.error.include-stacktrace=never")
                .contains("server.error.include-message=never")
                .contains("server.error.whitelabel.enabled=false");

        String css = Files.readString(Path.of("src/main/resources/static/css/lms.css"), StandardCharsets.UTF_8);
        assertThat(css)
                .contains(".navbar-actions")
                .contains("@media (max-width: 639px)")
                .contains(".identity-pill { display: none; }");
    }
}
