Feature: Upload Invitation Letter API Validation

  @api
  Scenario Outline: Validate POST Upload Invitation Letter for "<scenarioName>" scenario
    When User uploads file using "<method>" request to "<url>" with headers "<headers>" and file "<filePath>" and fileName "<fileName>"
    Then User verifies the response status code is <statusCode>
    And User verifies fields in response: "<contentType>" with content type "<fields>"

    Examples:
      | scenarioName          | method | url               | headers | filePath               | fileName               | statusCode | contentType | fields         |
      | Valid PDF Upload      | POST   | /api/v1/documents | NA      | Invitation_Letter.pdf  | Invitation_Letter.pdf  | 200        | json        | type,success |
