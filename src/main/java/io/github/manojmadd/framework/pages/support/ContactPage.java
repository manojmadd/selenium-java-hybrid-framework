package io.github.manojmadd.framework.pages.support;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.nio.file.Path;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/**
 * Toolshop /contact: the support-ticket form of the healthcare mapping. The attachment rule is the
 * shop's own: only .txt, and the file must be 0 KB.
 */
public class ContactPage extends BasePage {

  private static final By FIRST_NAME = dataTest("first-name");
  private static final By LAST_NAME = dataTest("last-name");
  private static final By EMAIL = dataTest("email");
  private static final By SUBJECT = dataTest("subject");
  private static final By MESSAGE = dataTest("message");
  private static final By ATTACHMENT = dataTest("attachment");
  private static final By SUBMIT = dataTest("contact-submit");
  private static final By SUCCESS = By.cssSelector(".alert-success");
  private static final By ERRORS = By.cssSelector(".alert-danger, [data-test$='-error']");

  public ContactPage open() {
    open("/contact");
    find(SUBMIT);
    return this;
  }

  public ContactPage fill(
      String firstName, String lastName, String email, String subject, String message) {
    if (isDisplayed(FIRST_NAME) && find(FIRST_NAME).isEnabled()) {
      type(FIRST_NAME, firstName);
      type(LAST_NAME, lastName);
      type(EMAIL, email);
    }
    new Select(find(SUBJECT)).selectByValue(subject);
    type(MESSAGE, message);
    return this;
  }

  public ContactPage attach(Path file) {
    find(ATTACHMENT).sendKeys(file.toAbsolutePath().toString());
    return this;
  }

  public ContactPage submit() {
    click(SUBMIT);
    return this;
  }

  public String successMessage() {
    WaitUtils.visible(driver, SUCCESS);
    return text(SUCCESS);
  }

  public String errors() {
    WaitUtils.until(driver, d -> !texts(ERRORS).isEmpty(), "Expected a contact form error");
    return String.join(" | ", texts(ERRORS));
  }

  public boolean isSubmitEnabled() {
    return find(SUBMIT).isEnabled();
  }
}
