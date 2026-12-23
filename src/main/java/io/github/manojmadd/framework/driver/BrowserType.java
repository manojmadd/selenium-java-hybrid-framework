package io.github.manojmadd.framework.driver;

import io.github.manojmadd.framework.exceptions.ConfigException;
import java.util.Locale;

/** Supported browsers; the value of -Dbrowser. */
public enum BrowserType {
  CHROME,
  EDGE,
  FIREFOX;

  public static BrowserType from(String value) {
    try {
      return valueOf(value.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new ConfigException("Unknown browser '" + value + "'. Use chrome, edge or firefox");
    }
  }
}
