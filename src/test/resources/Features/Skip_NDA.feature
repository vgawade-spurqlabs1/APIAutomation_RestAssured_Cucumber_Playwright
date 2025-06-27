Feature: Skip NDA API Validation

  @api
  Scenario Outline: Validate PUT Skip NDA API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName  | method | url                                                                                                                     | headers        | queryFile | bodyFile | statusCode | schemaFile          | contentType | fields                    |
      | Valid update  | PUT    | /api/v1/loan-syndications/923a3331-0b28-433e-8638-b8a5c29e7ea2/investors/83f16068-65e5-449f-8690-ecf284d8703f/skip-nda  | NA             | NA        | NA       | 200        | NA                  |             | NA                        |
      | Invalid input | PUT    | /api/v1/loan-syndications/988fb03a-f43c-4e12-a729-561c7ddad152/investors/14492d6d-7c76-42cd-ab07-c9d85671f4a9/skip-nda  | NA             | NA        | NA       | 400        | Skip_NDA_Schema_400 | json        | error, Illegal Argument   |
      | Unauthorized  | PUT    | /api/v1/loan-syndications/923a3331-0b28-433e-8638-b8a5c29e7ea2/investors/83f16068-65e5-449f-8690-ecf284d8703f/skip-nda  | InvalidHeaders | NA        | NA       | 401        | NA                  | text        | Jwt is expired            |
      | Forbidden     | PUT    | /api/v1/loan-syndications/923a3331-0b28-433e-8638-b8a5c29e7ea2/investors/83f16068-65e5-449f-8690-ecf284d8703f/skip-nda  | InvestorToken  | NA        | NA       | 403        | Skip_NDA_Schema_403 | json        | error,Unauthorized action |
      | Not Found     | PUT    | /api/v1/loan-syndications/923a3331-0b28-433e-8638-b8a5c249e7ea2/investors/83f16068-65e5-449f-8690-ecf284d8703f/skip-nda | NA             | NA        | NA       | 404        | Skip_NDA_Schema_404 | json        | error,Not Found           |