package io.github.manojmadd.framework.utils;

import java.security.SecureRandom;
import java.util.UUID;

/** Unique test data without Datafaker where a plain random suffices. */
public final class RandomUtils {

  private static final SecureRandom RANDOM = new SecureRandom();
  private static final String ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";

  private RandomUtils() {}

  public static String alphanumeric(int length) {
    StringBuilder sb = new StringBuilder(length);
    for (int i = 0; i < length; i++) {
      sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
    }
    return sb.toString();
  }

  public static String digits(int length) {
    StringBuilder sb = new StringBuilder(length);
    for (int i = 0; i < length; i++) {
      sb.append(RANDOM.nextInt(10));
    }
    return sb.toString();
  }

  public static String email(String prefix) {
    return prefix + "." + UUID.randomUUID().toString().substring(0, 8) + "@example.test";
  }

  public static int between(int minInclusive, int maxInclusive) {
    return minInclusive + RANDOM.nextInt(maxInclusive - minInclusive + 1);
  }

  public static <T> T oneOf(T[] values) {
    return values[RANDOM.nextInt(values.length)];
  }
}
