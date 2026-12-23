package io.github.manojmadd.tests.local;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.local.PrescriptionUploadPage;
import io.github.manojmadd.framework.utils.DateUtils;
import io.github.manojmadd.framework.utils.FileUtils;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

/** Prescription-only items need a valid scan: type, size and validity date are all enforced. */
public class PrescriptionUploadTests extends BaseTest {

  private PrescriptionUploadPage validForm() {
    return new PrescriptionUploadPage()
        .open()
        .chooseMedicine("amoxicillin")
        .validUntil(DateUtils.daysFromToday(30));
  }

  @Test(
      groups = {"smoke", "regression", "local", "upload"},
      description = "A valid PDF prescription is accepted and gets an Rx reference")
  public void validPdfIsAccepted() {
    PrescriptionUploadPage page =
        validForm().attach(FileUtils.resource("testdata/prescriptions/valid.pdf"));
    assertThat(page.fileInfo()).startsWith("valid.pdf");

    page.submit();

    assertThat(page.success()).contains("Prescription received").containsPattern("RX-\\d+-\\d+");
    assertThat(page.rowCount()).isEqualTo(1);
    assertThat(page.latestStatus()).isEqualTo("Pending review");
  }

  @Test(
      groups = {"regression", "local", "upload"},
      description = "A PNG scan is accepted too")
  public void validPngIsAccepted() {
    PrescriptionUploadPage page =
        validForm().attach(FileUtils.resource("testdata/prescriptions/valid.png")).submit();

    assertThat(page.success()).contains("Prescription received");
  }

  @Test(
      groups = {"regression", "local", "upload"},
      description = "A text file is rejected as the wrong type")
  public void wrongTypeIsRejected() {
    PrescriptionUploadPage page =
        validForm().attach(FileUtils.resource("testdata/prescriptions/wrong_type.txt")).submit();

    assertThat(page.error()).isEqualTo("Only PDF, JPG or PNG files are accepted.");
    assertThat(page.rowCount()).isZero();
  }

  @Test(
      groups = {"regression", "local", "upload"},
      description = "A file over 2 MB is rejected")
  public void oversizedFileIsRejected() {
    PrescriptionUploadPage page =
        validForm().attach(FileUtils.ofSize("too_big.pdf", 2 * 1024 * 1024 + 1)).submit();

    assertThat(page.error()).isEqualTo("The file must be 2 MB or smaller.");
  }

  @Test(
      groups = {"regression", "local", "upload"},
      description = "An expired prescription is rejected before the file is checked")
  public void expiredPrescriptionIsRejected() {
    PrescriptionUploadPage page =
        new PrescriptionUploadPage()
            .open()
            .chooseMedicine("metformin")
            .validUntil(DateUtils.daysFromToday(-1))
            .attach(FileUtils.resource("testdata/prescriptions/valid.pdf"))
            .submit();

    assertThat(page.error()).isEqualTo("This prescription has expired.");
  }

  @Test(
      groups = {"regression", "local", "upload"},
      description = "Submitting without a file asks for the prescription")
  public void missingFileIsRejected() {
    PrescriptionUploadPage page = validForm().submit();

    assertThat(page.error()).isEqualTo("Please attach your prescription.");
  }

  @Test(
      groups = {"regression", "local", "upload"},
      description = "Two uploads produce two distinct Rx references")
  public void eachUploadGetsItsOwnReference() {
    PrescriptionUploadPage page =
        validForm().attach(FileUtils.resource("testdata/prescriptions/valid.pdf")).submit();
    page.success();
    page.chooseMedicine("atorvastatin")
        .validUntil(DateUtils.daysFromToday(10))
        .attach(FileUtils.resource("testdata/prescriptions/valid.png"))
        .submit();
    page.success();

    assertThat(page.rxNumbers()).hasSize(2).doesNotHaveDuplicates();
  }
}
