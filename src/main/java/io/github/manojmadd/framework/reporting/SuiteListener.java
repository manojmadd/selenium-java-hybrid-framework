package io.github.manojmadd.framework.reporting;

import io.github.manojmadd.framework.config.ConfigManager;
import io.github.manojmadd.framework.db.TestLedger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;

/** Suite-level bookkeeping: the report is flushed once at the end and its path logged. */
public class SuiteListener implements ISuiteListener {

  private static final Logger LOG = LogManager.getLogger(SuiteListener.class);

  @Override
  public void onStart(ISuite suite) {
    TestLedger.startRun(
        ConfigManager.environment().name(),
        ConfigManager.target().name(),
        ConfigManager.config().browser(),
        suite.getName());
    LOG.info("Ledger run {} -> {}", TestLedger.runId(), TestLedger.file().toAbsolutePath());
    LOG.info(
        "Suite '{}' starting (retries per test: {})", suite.getName(), RetryAnalyzer.maxRetries());
  }

  @Override
  public void onFinish(ISuite suite) {
    ExtentManager.flush();
    TestLedger.finishRun(
        TestLedger.countResults("PASS"),
        TestLedger.countResults("FAIL"),
        TestLedger.countResults("SKIP"));
    LOG.info(
        "Suite '{}' finished. Extent report: {}",
        suite.getName(),
        ExtentManager.reportFile().toAbsolutePath());
  }
}
