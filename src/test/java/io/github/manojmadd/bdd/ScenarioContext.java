package io.github.manojmadd.bdd;

import java.util.HashMap;
import java.util.Map;

/**
 * Per-scenario state shared between step classes (the framework uses no DI container on purpose:
 * one thread, one scenario, one map). Cleared by the hooks after each scenario.
 */
public final class ScenarioContext {

  private static final ThreadLocal<Map<String, Object>> STATE =
      ThreadLocal.withInitial(HashMap::new);

  private ScenarioContext() {}

  public static void put(String key, Object value) {
    STATE.get().put(key, value);
  }

  @SuppressWarnings("unchecked")
  public static <T> T get(String key) {
    Object value = STATE.get().get(key);
    if (value == null) {
      throw new IllegalStateException("Nothing stored under '" + key + "' in this scenario");
    }
    return (T) value;
  }

  public static boolean has(String key) {
    return STATE.get().containsKey(key);
  }

  public static void clear() {
    STATE.remove();
  }
}
