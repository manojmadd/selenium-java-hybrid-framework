package io.github.manojmadd.framework.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * The shared validation layer for money: every cart, checkout and invoice assertion computes its
 * expected figure here instead of re-implementing the arithmetic in each test. BigDecimal with
 * HALF_UP to two places, which is what the shop displays.
 */
public final class PriceUtils {

  private PriceUtils() {}

  public static BigDecimal parse(String displayed) {
    String cleaned = displayed.replaceAll("[^0-9.\\-]", "");
    return new BigDecimal(cleaned).setScale(2, RoundingMode.HALF_UP);
  }

  public static BigDecimal lineTotal(BigDecimal unitPrice, int quantity) {
    return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
  }

  public static BigDecimal sum(List<BigDecimal> amounts) {
    return amounts.stream()
        .reduce(BigDecimal.ZERO, BigDecimal::add)
        .setScale(2, RoundingMode.HALF_UP);
  }

  public static String format(BigDecimal amount) {
    return "$" + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
  }

  /** Equal-installment amount for Buy Now Pay Later. */
  public static BigDecimal installment(BigDecimal total, int months) {
    return total.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
  }
}
