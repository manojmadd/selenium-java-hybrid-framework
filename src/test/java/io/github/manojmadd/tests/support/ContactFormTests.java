package io.github.manojmadd.tests.support;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.support.ContactPage;
import io.github.manojmadd.framework.utils.FileUtils;
import io.github.manojmadd.framework.utils.RandomUtils;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

/** Support ticket with attachment (Toolshop /contact). The shop only accepts an empty .txt file. */
public class ContactFormTests extends BaseTest {

  private static final String MESSAGE =
      "The order arrived with a damaged box and I would like to know how to return it. "
          + "Thank you.";

  @Test(
      groups = {"regression", "support"},
      description = "A guest can send a support message without an attachment")
  public void guestCanSendMessage() {
    ContactPage contact =
        new ContactPage()
            .open()
            .fill("Asha", "Patient", RandomUtils.email("asha"), "return", MESSAGE)
            .submit();

    assertThat(contact.successMessage()).contains("Thanks for your message");
  }

  @Test(
      groups = {"regression", "support", "upload"},
      description = "An empty .txt attachment is accepted")
  public void emptyTxtAttachmentIsAccepted() {
    ContactPage contact =
        new ContactPage()
            .open()
            .fill("Asha", "Patient", RandomUtils.email("asha"), "warranty", MESSAGE)
            .attach(FileUtils.resource("testdata/contact/empty.txt"))
            .submit();

    assertThat(contact.successMessage()).contains("Thanks for your message");
  }

  @Test(
      groups = {"regression", "support", "upload"},
      description = "A non-empty attachment is rejected by the shop's 0 KB rule")
  public void nonEmptyAttachmentIsRejected() {
    ContactPage contact =
        new ContactPage()
            .open()
            .fill("Asha", "Patient", RandomUtils.email("asha"), "warranty", MESSAGE)
            .attach(FileUtils.resource("testdata/contact/notes.txt"))
            .submit();

    assertThat(contact.errors()).containsIgnoringCase("file");
  }

  @Test(
      groups = {"regression", "support"},
      description = "A message shorter than 50 characters is rejected")
  public void shortMessageIsRejected() {
    ContactPage contact =
        new ContactPage()
            .open()
            .fill("Asha", "Patient", RandomUtils.email("asha"), "return", "Too short")
            .submit();

    assertThat(contact.errors()).containsIgnoringCase("50");
  }
}
