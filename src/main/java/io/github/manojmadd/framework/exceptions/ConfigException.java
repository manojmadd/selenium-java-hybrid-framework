package io.github.manojmadd.framework.exceptions;

/** Thrown when a configuration value is missing or invalid; fails fast before any browser opens. */
public class ConfigException extends FrameworkException {
  public ConfigException(String message) {
    super(message);
  }
}
