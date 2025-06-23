Feature: Profile API Validation

  @api
  Scenario Outline: Validate GET Profile API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<fields>"
    Examples:
      | scenarioName | method | url                  | headers | queryFile     | bodyFile | statusCode | schemaFile         | fields       |
      | Valid        | GET    | /api/v1/participants |         | Profile_Query | NA       | 200        | Profile_Schema     | type,success |
      | Invalid      | POST   | /api/v1/participants |         | Profile_Query | NA       | 403        | Profile_Schema_403 | type,error   |
