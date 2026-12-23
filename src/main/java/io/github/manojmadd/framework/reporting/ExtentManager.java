package io.github.manojmadd.framework.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import io.github.manojmadd.framework.config.ConfigManager;
import io.github.manojmadd.framework.config.FrameworkConfig;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One ExtentReports instance per JVM, written to target/reports. Created lazily on the first test
 * and flushed by the listener when the suite finishes. Environment facts go into the report's
 * system-info panel so a report is self-describing (which env, target, browser produced it).
 */
public final class ExtentManager {

  private static final Path REPORT_DIR = Paths.get("target", "reports");
  private static volatile ExtentReports extent;
  private static Path reportFile;

  private ExtentManager() {}

  public static ExtentReports get() {
    if (extent == null) {
      synchronized (ExtentManager.class) {
        if (extent == null) {
          extent = create();
        }
      }
    }
    return extent;
  }

  public static Path reportFile() {
    get();
    return reportFile;
  }

  private static ExtentReports create() {
    FrameworkConfig config = ConfigManager.config();
    String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    reportFile = REPORT_DIR.resolve("extent-" + stamp + ".html");
    ExtentSparkReporter spark = new ExtentSparkReporter(reportFile.toFile());
    spark.config().setTheme(Theme.STANDARD);
    spark.config().setDocumentTitle("Toolshop UI automation");
    spark
        .config()
        .setReportName(
            config.appName()
                + " · "
                + ConfigManager.environment()
                + " · "
                + ConfigManager.target());
    spark.config().setTimelineEnabled(true);

    ExtentReports reports = new ExtentReports();
    reports.attachReporter(spark);
    reports.setSystemInfo("Environment", ConfigManager.environment().name());
    reports.setSystemInfo("Target", ConfigManager.target().name());
    reports.setSystemInfo("Base URL", config.appBaseUrl());
    reports.setSystemInfo("Browser", config.browser() + (config.headless() ? " (headless)" : ""));
    reports.setSystemInfo("Grid", config.grid() ? config.gridUrl() : "local");
    reports.setSystemInfo("OS", System.getProperty("os.name"));
    reports.setSystemInfo("Java", System.getProperty("java.version"));
    reports.setSystemInfo(
        "Selenium",
        String.valueOf(
            org.openqa.selenium.WebDriver.class.getPackage().getImplementationVersion()));
    return reports;
  }

  public static void flush() {
    if (extent != null) {
      extent.flush();
    }
  }
}
