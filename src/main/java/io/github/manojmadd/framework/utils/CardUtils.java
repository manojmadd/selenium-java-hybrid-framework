package io.github.manojmadd.framework.utils;

/** Card-number helpers so test data can be validated before it reaches the UI. */
public final class CardUtils {

  private CardUtils() {}

  /** Luhn check on the digits of a card number (separators ignored). */
  public static boolean passesLuhn(String cardNumber) {
    String digits = cardNumber.replaceAll("\\D", "");
    if (digits.length() < 12) {
      return false;
    }
    int sum = 0;
    boolean doubleIt = false;
    for (int i = digits.length() - 1; i >= 0; i--) {
      int d = digits.charAt(i) - '0';
      if (doubleIt) {
        d *= 2;
        if (d > 9) {
          d -= 9;
        }
      }
      sum += d;
      doubleIt = !doubleIt;
    }
    return sum % 10 == 0;
  }

  /** Toolshop's display format: 4 groups of 4 digits separated by dashes. */
  public static String formatDashed(String digits) {
    String d = digits.replaceAll("\\D", "");
    return d.replaceAll("(.{4})(?=.)", "$1-");
  }
}
