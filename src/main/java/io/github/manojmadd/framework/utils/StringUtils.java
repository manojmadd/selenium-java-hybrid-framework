package io.github.manojmadd.framework.utils;

import java.text.Normalizer;
import java.util.Locale;

/** Text normalisation for assertions against UI copy. */
public final class StringUtils {

  private StringUtils() {}

  /** Collapses whitespace (including NBSP) and trims. */
  public static String squash(String value) {
    return value == null ? "" : value.replace('\u00a0', ' ').replaceAll("\\s+", " ").strip();
  }

  public static String slug(String value) {
    String ascii = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    return ascii.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
  }

  public static boolean containsIgnoreCase(String haystack, String needle) {
    return haystack != null
        && needle != null
        && haystack.toLowerCase(Locale.ROOT).contains(needle.toLowerCase(Locale.ROOT));
  }

  public static String mask(String secret) {
    if (secret == null || secret.length() <= 4) {
      return "****";
    }
    return "*".repeat(secret.length() - 4) + secret.substring(secret.length() - 4);
  }

  public static String digitsOnly(String value) {
    return value == null ? "" : value.replaceAll("\\D", "");
  }
}
