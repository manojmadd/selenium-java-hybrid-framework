package io.github.manojmadd.bdd;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;

/**
 * TestNG entry point for the BDD layer. Lives outside io.github.manojmadd.tests so the regression
 * suite's package scan does not run the features twice. Scenarios run in parallel through the data
 * provider; each gets its own browser from the hooks.
 */
@CucumberOptions(
    features = "src/test/resources/features",
    glue = "io.github.manojmadd.bdd",
    plugin = {"pretty", "html:target/reports/cucumber.html", "json:target/reports/cucumber.json"},
    publish = false)
public class RunCucumberTest extends AbstractTestNGCucumberTests {

  @Override
  @DataProvider(parallel = true)
  public Object[][] scenarios(ITestContext context) {
    return super.scenarios(context);
  }
}
