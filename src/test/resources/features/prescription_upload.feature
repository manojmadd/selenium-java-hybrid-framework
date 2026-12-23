@upload @local @regression
Feature: Prescription upload
  Prescription-only items need a valid scan: PDF, JPG or PNG, 2 MB at most, not expired.

  @smoke
  Scenario: Valid PDF prescription is accepted
    Given the prescription upload page is open for "amoxicillin" valid for 30 more days
    When the patient uploads "valid.pdf"
    Then the prescription is received with an Rx reference

  Scenario: Text file is rejected as the wrong type
    Given the prescription upload page is open for "metformin" valid for 30 more days
    When the patient uploads "wrong_type.txt"
    Then the upload is rejected with "Only PDF, JPG or PNG files are accepted."
