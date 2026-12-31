/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Shared Selenium WebDriver 4 base class for ST-01..ST-27 system and NFR tests with single cached Spring Boot server, explicit waits, slowMo demo mode, and failure screenshots.
 */
package edu.adu.lms.system;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Optional;
import java.util.logging.Level;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "lms.seed.enabled=true",
                "lms.seed.location=data/seed",
                "lms.auth.demo.enabled=true",
                "lms.reservation.scheduling.enabled=false",
                "spring.datasource.url=jdbc:h2:mem:lms_selenium_system_it;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
        }
)
public abstract class BaseSeleniumSystemIT {

    @LocalServerPort
    protected int port;

    protected WebDriver driver;
    protected WebDriverWait wait;
    private long slowMoMs;

    @RegisterExtension
    AfterTestExecutionCallback screenshotWatcher = (ExtensionContext context) -> {
        if (context.getExecutionException().isPresent()) {
            captureFailureScreenshot(context.getDisplayName());
        }
    };

    @BeforeEach
    void setUpBrowser() {
        boolean headless = Boolean.parseBoolean(System.getProperty("selenium.headless", "true"));
        this.slowMoMs = Long.parseLong(System.getProperty("selenium.slowMoMs", "0"));

        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=1440,900",
                "--lang=en-US",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage"
        );
        LoggingPreferences logPrefs = new LoggingPreferences();
        logPrefs.enable(LogType.BROWSER, Level.SEVERE);
        options.setCapability("goog:loggingPrefs", logPrefs);

        this.driver = new ChromeDriver(options);
        this.driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        this.wait = new WebDriverWait(this.driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDownBrowser() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }

    protected String url(String path) {
        if (path == null || path.isEmpty()) {
            return "http://localhost:" + port;
        }
        String normalized = path.startsWith("/") ? path : "/" + path;
        return "http://localhost:" + port + normalized;
    }

    protected void slowMo() {
        if (slowMoMs > 0) {
            try {
                Thread.sleep(slowMoMs);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    protected String jsessionId() {
        return Optional.ofNullable(driver.manage().getCookieNamed("JSESSIONID"))
                .map(c -> c.getValue())
                .orElse("");
    }

    private void captureFailureScreenshot(String testName) {
        if (!(driver instanceof TakesScreenshot ts)) {
            return;
        }
        try {
            Path dir = Path.of("target", "selenium-screenshots");
            Files.createDirectories(dir);
            Path src = ts.getScreenshotAs(OutputType.FILE).toPath();
            String safeName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
            if (safeName.length() > 100) {
                safeName = safeName.substring(0, 100);
            }
            Files.copy(src, dir.resolve(safeName + ".png"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // Diagnostic screenshot failure must not mask the original test failure
        }
    }
}
