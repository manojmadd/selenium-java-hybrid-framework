package io.github.manojmadd.framework.data.models;

import java.util.Map;

/**
 * Field values for one payment attempt, keyed by the data-test name of the input (bank_name,
 * credit_card_number, monthly_installments ...). Kept as a map so the Excel matrix can carry any
 * subset of fields per row.
 */
public record PaymentDetails(PaymentMethod method, Map<String, String> fields) {

  public static PaymentDetails validFor(PaymentMethod method) {
    return switch (method) {
      case BANK_TRANSFER ->
          new PaymentDetails(
              method,
              Map.of(
                  "bank_name",
                  "Demo Bank",
                  "account_name",
                  "Test Customer",
                  "account_number",
                  "123456789012"));
      case CASH_ON_DELIVERY -> new PaymentDetails(method, Map.of());
      case CREDIT_CARD ->
          new PaymentDetails(
              method,
              Map.of(
                  "credit_card_number", "4111-1111-1111-1111",
                  "expiration_date", "12/2030",
                  "cvv", "123",
                  "card_holder_name", "Test Customer"));
      case BUY_NOW_PAY_LATER -> new PaymentDetails(method, Map.of("monthly_installments", "6"));
      case GIFT_CARD ->
          new PaymentDetails(
              method, Map.of("gift_card_number", "ABCD1234EFGH5678", "validation_code", "1234"));
    };
  }
}
