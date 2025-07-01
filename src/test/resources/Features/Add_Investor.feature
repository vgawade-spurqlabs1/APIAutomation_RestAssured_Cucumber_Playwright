Feature: Add Investor API Validation

  @api @setupPDeal
  Scenario Outline: Validate POST Add Investor API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName   | method | url                                                                            | headers        | queryFile | bodyFile             | statusCode | schemaFile              | contentType | fields                    |
      | Valid creation | POST   | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b/link-investors  | NA             | NA        | Add_Investor_Request | 200        | NA                      | NA          | NA                        |
      | Bad Request    | POST   | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b_/link-investors | NA             | NA        | Add_Investor_Request | 400        | Add_Investor_Schema_400 | NA          | error,Illegal Argument    |
      | Unauthorized   | POST   | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b_/link-investors | InvalidHeaders | NA        | Add_Investor_Request | 401        | NA                      | text        | Jwt is expired            |
      | Forbidden      | POST   | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b/link-investors  | InvestorToken  | NA        | Add_Investor_Request | 403        | Add_Investor_Schema_403 | json        | error,Unauthorized action |
#      | Duplicate resource | POST   | /api/v1/loan-syndications/923a3331-0b28-433e-8638-b8a5c29e7ea2/link-investors  | InvestorToken  | NA        | Add_Investor_Request | 409        |                         |             |                           |
#      | Validation failed  | POST   | /api/v1/loan-syndications/923a3331-0b28-433e-8638-b8a5c29e7ea2/link-investors  | InvestorToken  | NA        | Add_Investor_Request | 422        |                         |             |                           |
