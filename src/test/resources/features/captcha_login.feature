@captcha @local @regression
Feature: CAPTCHA and OTP login
  The captcha is answered only through the hook the application exposes in test environments.
  Without the hook (env=prod) the scenario skips with the reason; it never tries to beat the image.

  @smoke
  Scenario: Patient signs in through the captcha hook and the test OTP
    Given the captcha login page is open with test hooks
    When the patient signs in through the captcha hook
    And enters the test OTP
    Then the patient dashboard welcomes "patient@medicart.test"
