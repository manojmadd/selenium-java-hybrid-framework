package io.github.manojmadd.framework.reporting;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import io.github.manojmadd.framework.db.TestLedger;
import io.github.manojmadd.framework.driver.DriverManager;
import io.github.manojmadd.framework.utils.ScreenshotUtils;
import java.nio.file.Path;
import java.util.Arrays;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Bridges TestNG events to the Extent report. Runs on the test's own thread, so the driver is still
 * alive on failure (BaseTest quits it in @AfterMethod, which TestNG calls after the listener's
 * onTestFailure): the screenshot shows the page exactly as the assertion saw it.
 */
public class TestListener implements ITestListener {

  private static final Logger LOG = LogManager.getLogger(TestListener.class);

  @Override
  public void onTestStart(ITestResult result) {
    String name = result.getMethod().getMethodName();
    String description = result.getMethod().getDescription();
    ExtentTest test =
        ExtentManager.get()
            .createTest(
                result.getTestClass().getRealClass().getSimpleName() + "." + name,
                description == null ? "" : description);
    test.assignCategory(result.getMethod().getGroups());
    Object[] params = result.getParameters();
    if (params.length > 0) {
      test.info("Parameters: " + Arrays.toString(params));
    }
    ExtentTestManager.set(test);
  }

  @Override
  public void onTestSuccess(ITestResult result) {
    record(result, "PASS");
    ExtentTestManager.get().pass("Passed");
    ExtentTestManager.remove();
  }

  @Override
  public void onTestFailure(ITestResult result) {
    record(result, "FAIL");
    ExtentTest test = ExtentTestManager.get();
    Throwable error = result.getThrowable();
    if (DriverManager.hasDriver()) {
      WebDriver driver = DriverManager.getDriver();
      try {
        String url = driver.getCurrentUrl();
        String title = driver.getTitle();
        test.info("URL at failure: " + url);
        test.info("Title at failure: " + title);
        LOG.warn(
            "{} failed at {} (title '{}'): {}",
            result.getMethod().getMethodName(),
            url,
            title,
            pageSnippet(driver));
        String base64 = ScreenshotUtils.base64(driver);
        Path file = ScreenshotUtils.capture(driver, result.getMethod().getMethodName());
        if (base64 != null) {
          test.fail(error, MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
        } else {
          test.fail(error);
        }
        if (file != null) {
          test.info("Screenshot file: " + file);
        }
      } catch (RuntimeException e) {
        LOG.warn("Could not capture failure evidence: {}", e.getMessage());
        test.fail(error);
      }
    } else {
      test.fail(error);
    }
    ExtentTestManager.remove();
  }

  /**
   * The first visible words of the page: tells a challenge or error page from a slow one in the CI
   * log.
   */
  private static String pageSnippet(WebDriver driver) {
    try {
      String text = driver.findElement(org.openqa.selenium.By.tagName("body")).getText();
      text = text.replaceAll("\s+", " ").strip();
      return text.length() > 160 ? text.substring(0, 160) + "..." : text;
    } catch (RuntimeException e) {
      return "(body not readable: " + e.getClass().getSimpleName() + ")";
    }
  }

  @Override
  public void onTestSkipped(ITestResult result) {
    record(result, result.wasRetried() ? "RETRY" : "SKIP");
    ExtentTest test = ExtentTestManager.get();
    if (test == null) {
      // skipped before onTestStart (e.g. a failed @BeforeMethod); still record it
      test = ExtentManager.get().createTest(result.getMethod().getMethodName());
    }
    if (result.wasRetried()) {
      test.log(Status.WARNING, "Failed, retrying (flaky)");
      if (result.getThrowable() != null) {
        test.log(Status.WARNING, result.getThrowable().getMessage());
      }
    } else {
      test.skip(result.getThrowable() == null ? "Skipped" : result.getThrowable().getMessage());
    }
    ExtentTestManager.remove();
  }

  @Override
  public void onStart(ITestContext context) {
    LOG.info("Test context '{}' starting", context.getName());
  }

  @Override
  public void onFinish(ITestContext context) {
    LOG.info(
        "Test context '{}' finished: passed={} failed={} skipped={}",
        context.getName(),
        context.getPassedTests().size(),
        context.getFailedTests().size(),
        context.getSkippedTests().size());
    ExtentManager.flush();
  }

  /**
   * Every outcome also lands in the SQLite ledger, so CI can query history without parsing HTML.
   */
  private static void record(ITestResult result, String status) {
    try {
      TestLedger.recordResult(
          result.getTestClass().getRealClass().getSimpleName(),
          result.getMethod().getMethodName(),
          status,
          result.getEndMillis() - result.getStartMillis(),
          result.getThrowable() == null ? null : result.getThrowable().getMessage());
    } catch (RuntimeException e) {
      LOG.warn("Ledger write failed: {}", e.getMessage());
    }
  }
}
