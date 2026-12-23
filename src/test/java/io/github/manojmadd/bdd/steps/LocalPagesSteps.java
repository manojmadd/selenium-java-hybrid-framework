package io.github.manojmadd.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.manojmadd.bdd.ScenarioContext;
import io.github.manojmadd.framework.pages.local.CaptchaLoginPage;
import io.github.manojmadd.framework.pages.local.OtpPage;
import io.github.manojmadd.framework.pages.local.PrescriptionUploadPage;
import io.github.manojmadd.framework.utils.DateUtils;
import io.github.manojmadd.framework.utils.FileUtils;
import org.testng.SkipException;

public class LocalPagesSteps {

  @Given("the captcha login page is open with test hooks")
  public void captchaLoginOpen() {
    CaptchaLoginPage login = new CaptchaLoginPage().open();
    if (!login.captcha().hasTestHook()) {
      throw new SkipException(
          "Captcha has no test hook on this environment; not automatable by policy");
    }
    ScenarioContext.put("captchaLogin", login);
  }

  @When("the patient signs in through the captcha hook")
  public void signsInThroughHook() {
    CaptchaLoginPage login = ScenarioContext.get("captchaLogin");
    ScenarioContext.put(
        "otp",
        login.loginWithTestHook(CaptchaLoginPage.VALID_EMAIL, CaptchaLoginPage.VALID_PASSWORD));
  }

  @When("enters the test OTP")
  public void entersTestOtp() {
    OtpPage otp = ScenarioContext.get("otp");
    ScenarioContext.put("welcome", otp.enterTestOtp());
  }

  @Then("the patient dashboard welcomes {string}")
  public void dashboardWelcomes(String email) {
    String welcome = ScenarioContext.get("welcome");
    assertThat(welcome).isEqualTo("Welcome back, " + email);
  }

  @Given("the prescription upload page is open for {string} valid for {int} more days")
  public void prescriptionPageOpen(String medicine, int days) {
    ScenarioContext.put(
        "rx",
        new PrescriptionUploadPage()
            .open()
            .chooseMedicine(medicine)
            .validUntil(DateUtils.daysFromToday(days)));
  }

  @When("the patient uploads {string}")
  public void uploads(String fixture) {
    PrescriptionUploadPage page = ScenarioContext.get("rx");
    page.attach(FileUtils.resource("testdata/prescriptions/" + fixture)).submit();
  }

  @Then("the prescription is received with an Rx reference")
  public void prescriptionReceived() {
    PrescriptionUploadPage page = ScenarioContext.get("rx");
    assertThat(page.success()).contains("Prescription received").containsPattern("RX-\\d+-\\d+");
  }

  @Then("the upload is rejected with {string}")
  public void uploadRejected(String message) {
    PrescriptionUploadPage page = ScenarioContext.get("rx");
    assertThat(page.error()).isEqualTo(message);
  }
}
