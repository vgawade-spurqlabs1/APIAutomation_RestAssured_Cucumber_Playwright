Feature: Decline API Validation

  @api
  Scenario Outline: Validate POST Decline API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName       | method | url                                                                                                                    | headers        | queryFile | bodyFile        | statusCode | schemaFile         | contentType | fields                    |
      | Valid creation     | POST   | /api/v1/loan-syndications/20edfa05-4c37-4086-ba5e-05be51bd8e32/investors/72eb8dcd-de99-4100-ac9d-968044b3638f/decline  | NA             | NA        | Decline_Request | 200        | NA                 | NA          | NA                        |
      | Bad Request        | POST   | /api/v1/loan-syndications/479acfb7-f239-4ec0-a418-3ba638b0d832_/investors/4e209b4d-d605-4116-bcfa-2e7bbc8f9fe9/decline | NA             | NA        | Decline_Request | 400        | Decline_Schema_400 | NA          | error,Illegal Argument    |
      | Unauthorized       | POST   | /api/v1/loan-syndications/479acfb7-f239-4ec0-a418-3ba638b0d832/investors/4e209b4d-d605-4116-bcfa-2e7bbc8f9fe9/decline  | InvalidHeaders | NA        | Decline_Request | 401        | NA                 | text        | Jwt is expired            |
      | Forbidden          | POST   | /api/v1/loan-syndications/479acfb7-f239-4ec0-a418-3ba638b0d832/investors/4e209b4d-d605-4116-bcfa-2e7bbc8f9fe9/decline  | InvestorToken  | NA        | Decline_Request | 403        | Decline_Schema_403 | json        | error,Unauthorized action |
#      | Duplicate resource | POST   | /api/v1/loan-syndications/479acfb7-f239-4ec0-a418-3ba638b0d832/investors/4e209b4d-d605-4116-bcfa-2e7bbc8f9fe9/decline  | InvestorToken  | NA        | Decline_Request | 409        |                    |             |                           |
#      | Validation failed  | POST   | /api/v1/loan-syndications/479acfb7-f239-4ec0-a418-3ba638b0d832/investors/4e209b4d-d605-4116-bcfa-2e7bbc8f9fe9/decline  | InvestorToken  | NA        | Decline_Request | 422        |                    |             |                           |
