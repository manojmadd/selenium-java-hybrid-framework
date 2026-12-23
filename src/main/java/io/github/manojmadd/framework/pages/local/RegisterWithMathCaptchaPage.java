package io.github.manojmadd.framework.pages.local;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openqa.selenium.By;

/**
 * Registration tab with a readable math challenge ("7 + 5 = ?"). Solving a challenge the page
 * states in plain text is legitimate automation: no hook needed, no pixels read.
 */
public class RegisterWithMathCaptchaPage extends BasePage {

  private static final Pattern QUESTION = Pattern.compile("(\\d+)\\s*\\+\\s*(\\d+)");
  private static final By SECTION = dataTest("register-section");
  private static final By NAME = dataTest("reg-name");
  private static final By EMAIL = dataTest("reg-email");
  private static final By PASSWORD = dataTest("reg-password");
  private static final By MATH_QUESTION = dataTest("math-question");
  private static final By MATH_ANSWER = dataTest("math-answer");
  private static final By SUBMIT = dataTest("register-submit");
  private static final By ERROR = dataTest("register-error");
  private static final By SUCCESS = dataTest("register-success");

  public RegisterWithMathCaptchaPage waitForShown() {
    WaitUtils.visible(driver, SECTION);
    return this;
  }

  public RegisterWithMathCaptchaPage fill(String name, String email, String password) {
    type(NAME, name);
    type(EMAIL, email);
    type(PASSWORD, password);
    return this;
  }

  public int solveMathChallenge() {
    Matcher m = QUESTION.matcher(text(MATH_QUESTION));
    if (!m.find()) {
      throw new IllegalStateException("Unreadable math challenge: " + text(MATH_QUESTION));
    }
    int answer = Integer.parseInt(m.group(1)) + Integer.parseInt(m.group(2));
    type(MATH_ANSWER, String.valueOf(answer));
    return answer;
  }

  public RegisterWithMathCaptchaPage answerMath(String answer) {
    type(MATH_ANSWER, answer);
    return this;
  }

  public RegisterWithMathCaptchaPage submit() {
    click(SUBMIT);
    return this;
  }

  public String success() {
    WaitUtils.visible(driver, SUCCESS);
    return text(SUCCESS);
  }

  public String error() {
    WaitUtils.until(driver, d -> !text(ERROR).isBlank(), "Expected a registration error");
    return text(ERROR);
  }
}
