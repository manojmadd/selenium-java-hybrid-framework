package io.github.manojmadd.framework.exceptions;

/**
 * Thrown when a page shows a CAPTCHA and no test hook is available to answer it. Tests translate it
 * into a TestNG skip with this message, so the report says why the scenario did not run instead of
 * pretending the CAPTCHA was beaten.
 */
public class CaptchaNotAutomatableException extends FrameworkException {

  public CaptchaNotAutomatableException(String message) {
    super(message);
  }
}
