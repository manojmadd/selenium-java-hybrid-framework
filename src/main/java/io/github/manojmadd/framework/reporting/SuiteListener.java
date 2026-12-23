package io.github.manojmadd.framework.reporting;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;

/** Suite-level bookkeeping: the report is flushed once at the end and its path logged. */
public class SuiteListener implements ISuiteListener {

  private static final Logger LOG = LogManager.getLogger(SuiteListener.class);

  @Override
  public void onStart(ISuite suite) {
    LOG.info(
        "Suite '{}' starting (retries per test: {})", suite.getName(), RetryAnalyzer.maxRetries());
  }

  @Override
  public void onFinish(ISuite suite) {
    ExtentManager.flush();
    LOG.info(
        "Suite '{}' finished. Extent report: {}",
        suite.getName(),
        ExtentManager.reportFile().toAbsolutePath());
  }
}
