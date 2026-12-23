package io.github.manojmadd.framework.utils;

import java.util.Optional;

/** System property first, then environment variable, then default: how CI overrides config. */
public final class EnvUtils {

  private EnvUtils() {}

  public static String get(String key, String defaultValue) {
    return lookup(key).orElse(defaultValue);
  }

  public static boolean flag(String key, boolean defaultValue) {
    return lookup(key).map(Boolean::parseBoolean).orElse(defaultValue);
  }

  public static Optional<String> lookup(String key) {
    String prop = System.getProperty(key);
    if (prop != null && !prop.isBlank()) {
      return Optional.of(prop.trim());
    }
    String env = System.getenv(key.toUpperCase().replace('.', '_'));
    return env == null || env.isBlank() ? Optional.empty() : Optional.of(env.trim());
  }

  public static boolean isCi() {
    return flag("ci", false) || System.getenv("CI") != null || System.getenv("JENKINS_URL") != null;
  }
}
