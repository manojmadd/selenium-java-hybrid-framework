package io.github.manojmadd.framework.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.Config.LoadPolicy;
import org.aeonbits.owner.Config.LoadType;
import org.aeonbits.owner.Config.Sources;

/**
 * Typed view of config/{env}.properties. System properties win over the file, so any value can be
 * overridden on the command line (-Dapp.baseUrl=...). The env file is chosen by {@link
 * Environment}; the value is injected through the ${env} variable in @Sources.
 */
@LoadPolicy(LoadType.MERGE)
@Sources({
  "system:properties",
  "classpath:config/${env}.properties",
  "classpath:config/qa.properties"
})
public interface FrameworkConfig extends Config {

  @Key("app.baseUrl")
  String appBaseUrl();

  @Key("app.name")
  @DefaultValue("Toolshop")
  String appName();

  @Key("local.baseUrl")
  @DefaultValue("http://localhost:8085")
  String localBaseUrl();

  @Key("local.port")
  @DefaultValue("8085")
  int localPort();

  @Key("local.mode")
  @DefaultValue("qa")
  String localMode();

  @Key("browser")
  @DefaultValue("chrome")
  String browser();

  @Key("headless")
  @DefaultValue("true")
  boolean headless();

  @Key("grid")
  @DefaultValue("false")
  boolean grid();

  @Key("grid.url")
  @DefaultValue("http://localhost:4444")
  String gridUrl();

  @Key("timeout.explicitSeconds")
  @DefaultValue("15")
  int explicitTimeoutSeconds();

  @Key("timeout.pageLoadSeconds")
  @DefaultValue("60")
  int pageLoadTimeoutSeconds();

  @Key("browser.windowWidth")
  @DefaultValue("1366")
  int windowWidth();

  @Key("browser.windowHeight")
  @DefaultValue("900")
  int windowHeight();

  @Key("user.customer.email")
  String customerEmail();

  @Key("user.customer.password")
  String customerPassword();

  @Key("user.admin.email")
  String adminEmail();

  @Key("user.admin.password")
  String adminPassword();
}
