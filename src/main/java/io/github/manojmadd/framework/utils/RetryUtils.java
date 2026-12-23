package io.github.manojmadd.framework.utils;

import java.time.Duration;
import java.util.function.Supplier;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.FluentWait;

/**
 * Re-run a short read that can hit a stale element while a framework re-renders. Built on
 * Selenium's FluentWait so the pacing is declared, not slept.
 */
public final class RetryUtils {

  private static final Duration STALE_WINDOW = Duration.ofSeconds(3);
  private static final Duration POLL = Duration.ofMillis(150);

  private RetryUtils() {}

  public static <T> T onStale(Supplier<T> action) {
    return new FluentWait<>(action)
        .withTimeout(STALE_WINDOW)
        .pollingEvery(POLL)
        .ignoring(StaleElementReferenceException.class)
        .withMessage("element kept going stale for " + STALE_WINDOW)
        .until(Supplier::get);
  }
}
