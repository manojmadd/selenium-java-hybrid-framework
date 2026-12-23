package io.github.manojmadd.framework.pages.local;

import io.github.manojmadd.framework.config.ConfigManager;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.server.LocalDemoServer;
import io.github.manojmadd.framework.utils.JsUtils;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.nio.file.Path;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/** demo-app/prescription-upload.html: medicine, validity date, file, submit, Rx table. */
public class PrescriptionUploadPage extends BasePage {

  private static final By MEDICINE = dataTest("medicine");
  private static final By VALID_UNTIL = dataTest("valid-until");
  private static final By FILE = dataTest("rx-file");
  private static final By FILE_INFO = dataTest("file-info");
  private static final By SUBMIT = dataTest("rx-submit");
  private static final By ERROR = dataTest("rx-error");
  private static final By SUCCESS = dataTest("rx-success");
  private static final By RX_ROW = dataTest("rx-row");
  private static final By RX_NUMBER = dataTest("rx-number");
  private static final By RX_STATUS = dataTest("rx-status");

  public PrescriptionUploadPage open() {
    LocalDemoServer.ensureStarted();
    driver.get(ConfigManager.config().localBaseUrl() + "/prescription-upload.html");
    find(SUBMIT);
    return this;
  }

  public PrescriptionUploadPage chooseMedicine(String value) {
    new Select(find(MEDICINE)).selectByValue(value);
    return this;
  }

  /**
   * Date inputs in Chrome accept keyboard entry as ddmmyyyy or yyyy-mm-dd depending on locale; JS
   * keeps it exact.
   */
  public PrescriptionUploadPage validUntil(String isoDate) {
    JsUtils.setValue(driver, find(VALID_UNTIL), isoDate);
    return this;
  }

  /** Standard Selenium upload: send the absolute path to the file input, no OS dialog involved. */
  public PrescriptionUploadPage attach(Path file) {
    find(FILE).sendKeys(file.toAbsolutePath().toString());
    WaitUtils.until(driver, d -> !text(FILE_INFO).isBlank(), "Expected the file name to show");
    return this;
  }

  public String fileInfo() {
    return text(FILE_INFO);
  }

  public PrescriptionUploadPage submit() {
    click(SUBMIT);
    return this;
  }

  public String error() {
    WaitUtils.until(driver, d -> !text(ERROR).isBlank(), "Expected an upload error");
    return text(ERROR);
  }

  public String success() {
    WaitUtils.visible(driver, SUCCESS);
    return text(SUCCESS);
  }

  public List<String> rxNumbers() {
    return texts(RX_NUMBER);
  }

  public int rowCount() {
    return findAll(RX_ROW).size();
  }

  public String latestStatus() {
    List<String> statuses = texts(RX_STATUS);
    return statuses.isEmpty() ? "" : statuses.get(statuses.size() - 1);
  }
}
