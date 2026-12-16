package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.demo.AppServer;
import com.demo.repository.DataStore;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

public abstract class BaseSeleniumTest {
    protected static Tomcat tomcat;
    protected static String baseUrl;
    private static ExtentReports extent;

    protected WebDriver driver;
    protected WebDriverWait wait;

    private static synchronized ExtentReports getExtent() {
        if (extent == null) {
            try {
                Path reportDir = Paths.get("target", "extent-reports");
                Files.createDirectories(reportDir);
                ExtentSparkReporter spark = new ExtentSparkReporter(
                        reportDir.resolve("selenium-extent-report.html").toString());
                spark.config().setReportName("Selenium POM UI Test Report - Clinic Schedule Mini");
                spark.config().setDocumentTitle("Selenium Extent Report");
                extent = new ExtentReports();
                extent.attachReporter(spark);
                extent.setSystemInfo("Browser", "Chrome Headless");
            } catch (IOException e) {
                throw new RuntimeException("Không thể khởi tạo Selenium ExtentReport", e);
            }
        }
        return extent;
    }

    @RegisterExtension
    final TestWatcher extentWatcher = new TestWatcher() {
        @Override
        public void testSuccessful(ExtensionContext context) {
            logAndQuit(context, Status.PASS, null);
        }

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            logAndQuit(context, Status.FAIL, cause);
        }

        @Override
        public void testAborted(ExtensionContext context, Throwable cause) {
            logAndQuit(context, Status.SKIP, cause);
        }

        private void logAndQuit(ExtensionContext context, Status status, Throwable cause) {
            String testName = context.getTestClass().map(Class::getSimpleName).orElse("SeleniumTest")
                    + "." + context.getRequiredTestMethod().getName();
            ExtentTest test = getExtent().createTest(testName, context.getDisplayName());
            String base64 = captureScreenshot(context.getRequiredTestMethod().getName());
            if (cause != null) {
                if (base64 != null) {
                    test.log(status, cause, MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
                } else {
                    test.log(status, cause);
                }
            } else {
                if (base64 != null) {
                    test.log(status, "Passed", MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
                } else {
                    test.log(status, "Passed");
                }
            }
            if (driver != null) {
                driver.quit();
                driver = null;
            }
        }
    };

    @BeforeAll
    static void startServer() throws Exception {
        getExtent();
        String externalUrl = System.getProperty("baseUrl", System.getenv("BASE_URL"));
        if (externalUrl != null && !externalUrl.trim().isEmpty()) {
            baseUrl = externalUrl.trim().replaceAll("/+$", "");
            return;
        }
        if (tomcat == null) {
            int port = findFreePort();
            tomcat = AppServer.createAndStart(port);
            baseUrl = "http://localhost:" + port;
        }
    }

    @AfterAll
    static void stopServerAndFlushReport() throws Exception {
        if (extent != null) {
            extent.flush();
        }
        if (tomcat != null) {
            tomcat.stop();
            tomcat.destroy();
            tomcat = null;
        }
    }

    @BeforeEach
    void setUpBrowser() {
        DataStore.getInstance().reset();
        ChromeOptions options = new ChromeOptions();
        if (!"false".equalsIgnoreCase(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1366,900", "--no-sandbox", "--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected String dynamicSuffix() {
        String ts = String.valueOf(System.currentTimeMillis());
        return ts.substring(ts.length() - 6);
    }

    private String captureScreenshot(String name) {
        if (driver == null) {
            return null;
        }
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Paths.get("target", "screenshots");
            Files.createDirectories(dir);
            Files.copy(src.toPath(), dir.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }
}
