package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ExtentTestNGListener implements ITestListener {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private static synchronized ExtentReports getExtent() {
        if (extent == null) {
            try {
                Path reportDir = Paths.get("target", "extent-reports");
                Files.createDirectories(reportDir);
                ExtentSparkReporter spark = new ExtentSparkReporter(
                        reportDir.resolve("testng-extent-report.html").toString());
                spark.config().setReportName("TestNG Servlet Test Report - Clinic Schedule Mini");
                spark.config().setDocumentTitle("TestNG Extent Report");
                extent = new ExtentReports();
                extent.attachReporter(spark);
                extent.setSystemInfo("Framework", "TestNG 7.10.2 + Mockito");
            } catch (Exception e) {
                throw new RuntimeException("Không thể khởi tạo TestNG ExtentReport", e);
            }
        }
        return extent;
    }

    @Override
    public void onStart(ITestContext context) {
        getExtent();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName()
                + "." + result.getMethod().getMethodName();
        String desc = result.getMethod().getDescription();
        ExtentTest test = getExtent().createTest(name, desc != null ? desc : "");
        for (String group : result.getMethod().getGroups()) {
            test.assignCategory(group);
        }
        CURRENT_TEST.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        CURRENT_TEST.get().log(Status.PASS, "Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        CURRENT_TEST.get().log(Status.FAIL, result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        CURRENT_TEST.get().log(Status.SKIP, result.getThrowable());
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
