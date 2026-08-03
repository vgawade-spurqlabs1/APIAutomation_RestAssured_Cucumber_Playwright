Feature: Auth - Create Token API Validation

  @api
  Scenario Outline: Validate POST Auth API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName        | method | url   | headers       | queryFile | bodyFile             | statusCode | schemaFile      | contentType | fields |
      | Auth Valid Creds    | POST   | /auth | NoAuthHeader  | NA        | Auth_Request_200     | 200        | Auth_Schema_200 | NA          | NA     |
      | Auth Invalid Creds  | POST   | /auth | NoAuthHeader  | NA        | Auth_Request_Invalid | 200        | NA              | NA          | NA     |
