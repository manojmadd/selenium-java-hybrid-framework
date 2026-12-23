package io.github.manojmadd.framework.config;

import java.util.Locale;

/**
 * Which build of the shop the suite points at. MAIN is the stable demo, WITH_BUGS the twin that
 * ships deliberate defects; the same suite must fail there.
 */
public enum Target {
  MAIN("https://practicesoftwaretesting.com"),
  WITH_BUGS("https://with-bugs.practicesoftwaretesting.com");

  private final String baseUrl;

  Target(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  public String baseUrl() {
    return baseUrl;
  }

  public static Target fromSystemProperty() {
    String value = System.getProperty("target", "main").trim().toLowerCase(Locale.ROOT);
    return switch (value) {
      case "main" -> MAIN;
      case "with-bugs", "withbugs", "bugs" -> WITH_BUGS;
      default ->
          throw new io.github.manojmadd.framework.exceptions.ConfigException(
              "Unknown target '" + value + "'. Use main or with-bugs");
    };
  }
}
