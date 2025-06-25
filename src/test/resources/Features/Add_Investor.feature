Feature: Add Investor API Validation

  @api
  Scenario Outline: Validate POST Add Investor API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<fields>"
    Examples:
      | scenarioName | method | url                                                                           | headers        | queryFile | bodyFile             | statusCode | schemaFile | fields         |
#      | Valid        | POST   | /api/v1/loan-syndications/923a3331-0b28-433e-8638-b8a5c29e7ea2/link-investors | NA             | NA        | Add_Investor_Request | 200        | NA         |                |
#      | Forbidden    | POST   | /api/v1/loan-syndications/923a3331-0b28-433e-8638-b8a5c29e7ea2/link-investors | InvalidHeaders | NA        | Add_Investor_Request | 401        | NA         | Jwt is expired |
