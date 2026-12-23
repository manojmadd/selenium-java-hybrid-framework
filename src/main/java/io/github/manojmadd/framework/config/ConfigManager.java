package io.github.manojmadd.framework.config;

import java.util.Map;
import org.aeonbits.owner.ConfigFactory;

/**
 * Single entry point for configuration. Resolves env and target once, then hands out the typed
 * {@link FrameworkConfig}. The target's base URL overrides app.baseUrl so that -Dtarget=with-bugs
 * works for every environment file.
 */
public final class ConfigManager {

  private static final Environment ENVIRONMENT = Environment.fromSystemProperty();
  private static final Target TARGET = Target.fromSystemProperty();
  private static final FrameworkConfig CONFIG = load();

  private ConfigManager() {}

  private static FrameworkConfig load() {
    ConfigFactory.setProperty("env", ENVIRONMENT.fileName());
    Map<String, String> overrides =
        System.getProperty("target") == null ? Map.of() : Map.of("app.baseUrl", TARGET.baseUrl());
    return ConfigFactory.create(FrameworkConfig.class, overrides);
  }

  public static FrameworkConfig config() {
    return CONFIG;
  }

  public static Environment environment() {
    return ENVIRONMENT;
  }

  public static Target target() {
    return TARGET;
  }
}
