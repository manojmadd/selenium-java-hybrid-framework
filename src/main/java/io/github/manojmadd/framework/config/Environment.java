package io.github.manojmadd.framework.config;

import java.util.Locale;

/** The three deployment environments the suite can run against; selected with -Denv. */
public enum Environment {
  DEV,
  QA,
  PROD;

  public static Environment fromSystemProperty() {
    String value = System.getProperty("env", "qa");
    try {
      return valueOf(value.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new io.github.manojmadd.framework.exceptions.ConfigException(
          "Unknown env '" + value + "'. Use one of: dev, qa, prod");
    }
  }

  public String fileName() {
    return name().toLowerCase(Locale.ROOT);
  }
}
