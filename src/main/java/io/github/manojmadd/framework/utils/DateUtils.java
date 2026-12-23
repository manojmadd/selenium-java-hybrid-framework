package io.github.manojmadd.framework.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Dates the way the shop and the demo pages spell them. */
public final class DateUtils {

  public static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;
  public static final DateTimeFormatter SHOP_TIMESTAMP =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  public static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

  private DateUtils() {}

  public static String today() {
    return LocalDate.now().format(ISO);
  }

  public static String daysFromToday(long days) {
    return LocalDate.now().plusDays(days).format(ISO);
  }

  public static String yearsAgo(long years) {
    return LocalDate.now().minusYears(years).format(ISO);
  }

  /** "MM/yyyy" as the credit-card expiry field wants it, for a date safely in the future. */
  public static String futureCardExpiry(long yearsAhead) {
    LocalDate d = LocalDate.now().plusYears(yearsAhead);
    return String.format("%02d/%d", d.getMonthValue(), d.getYear());
  }

  public static String fileStamp() {
    return LocalDateTime.now().format(FILE_STAMP);
  }

  public static LocalDateTime parseShopTimestamp(String value) {
    return LocalDateTime.parse(value.trim(), SHOP_TIMESTAMP);
  }

  public static boolean isToday(LocalDateTime value, ZoneId zone) {
    return value.atZone(zone).toLocalDate().equals(LocalDate.now(zone));
  }
}
