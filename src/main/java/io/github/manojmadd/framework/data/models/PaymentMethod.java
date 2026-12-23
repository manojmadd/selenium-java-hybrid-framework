package io.github.manojmadd.framework.data.models;

/** The five payment methods of the checkout; value = option value of the payment-method select. */
public enum PaymentMethod {
  BANK_TRANSFER("bank-transfer", "Bank Transfer"),
  CASH_ON_DELIVERY("cash-on-delivery", "Cash on Delivery"),
  CREDIT_CARD("credit-card", "Credit Card"),
  BUY_NOW_PAY_LATER("buy-now-pay-later", "Buy Now Pay Later"),
  GIFT_CARD("gift-card", "Gift Card");

  private final String value;
  private final String label;

  PaymentMethod(String value, String label) {
    this.value = value;
    this.label = label;
  }

  public String value() {
    return value;
  }

  public String label() {
    return label;
  }

  public static PaymentMethod fromValue(String value) {
    for (PaymentMethod m : values()) {
      if (m.value.equalsIgnoreCase(value)
          || m.label.equalsIgnoreCase(value)
          || m.name().equalsIgnoreCase(value)) {
        return m;
      }
    }
    throw new IllegalArgumentException("Unknown payment method: " + value);
  }
}
