Feature: Enter Expected Amount API Validation

  @api
  Scenario Outline: Validate POST Enter Expected Amount API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName   | method | url                                                                                                                            | headers        | queryFile | bodyFile                      | statusCode | schemaFile              | contentType | fields                    |
      | Valid creation | POST   | /api/v1/loan-syndications/02d03fe4-6b10-4828-b122-dd605536d61c/investors/d453eebc-de00-4138-96f2-bec240259393/update-estimate  | NA             | NA        | Enter_Expected_Amount_Request | 200        | NA                      | NA          | NA                        |
      | Bad Request    | POST   | /api/v1/loan-syndications/02d03fe4-6b10-4828-b122-dd605536d61c_/investors/d453eebc-de00-4138-96f2-bec240259393/update-estimate | NA             | NA        | Enter_Expected_Amount_Request | 400        | Add_Investor_Schema_400 | NA          | error,Illegal Argument    |
      | Unauthorized   | POST   | /api/v1/loan-syndications/02d03fe4-6b10-4828-b122-dd605536d61c/investors/d453eebc-de00-4138-96f2-bec240259393/update-estimate  | InvalidHeaders | NA        | Enter_Expected_Amount_Request | 401        | NA                      | text        | Jwt is expired            |
      | Forbidden      | POST   | /api/v1/loan-syndications/02d03fe4-6b10-4828-b122-dd605536d61c/investors/d453eebc-de00-4138-96f2-bec240259393/update-estimate  | InvestorToken  | NA        | Enter_Expected_Amount_Request | 403        | Add_Investor_Schema_403 | json        | error,Unauthorized action |
#      | Duplicate resource | POST   | /api/v1/loan-syndications/02d03fe4-6b10-4828-b122-dd605536d61c/investors/d453eebc-de00-4138-96f2-bec240259393/update-estimate  | InvestorToken  | NA        | Enter_Expected_Amount_Request | 409        | Add_Investor_Schema_403 | json        | error,Unauthorized action |
#      | Validation failed  | POST   | /api/v1/loan-syndications/02d03fe4-6b10-4828-b122-dd605536d61c/investors/d453eebc-de00-4138-96f2-bec240259393/update-estimate  | InvestorToken  | NA        | Enter_Expected_Amount_Request | 422        | Add_Investor_Schema_403 | json        | error,Unauthorized action |
