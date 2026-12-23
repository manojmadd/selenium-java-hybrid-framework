package io.github.manojmadd.framework.exceptions;

/** Base unchecked exception for framework-level failures (not test assertion failures). */
public class FrameworkException extends RuntimeException {
  public FrameworkException(String message) {
    super(message);
  }

  public FrameworkException(String message, Throwable cause) {
    super(message, cause);
  }
}
