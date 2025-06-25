Feature: Invitation Group API Validation

  @api
  Scenario Outline: Validate GET Invitation Group API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<fields>"
    Examples:
      | scenarioName | method | url                                                                               | headers       | queryFile | bodyFile | statusCode | schemaFile                  | fields                    |
      | Valid        | GET    | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b/invitation-groups  | NA            | NA        | NA       | 200        | Invitation_Group_Schema_200 |                           |
      | Forbidden    | GET    | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b/invitation-groups  | InvestorToken | NA        | NA       | 403        | Invitation_Group_Schema_403 | error,Unauthorized action |
#      | Invalid ID format | GET    | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b/invitation-groups | NA      | NA        | NA       | 400        | NA                          |        |
#      | Unauthorized      | GET    | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b/invitation-groups | InvalidHeaders | NA        | NA       | 401        | Primary_Deal_Schema_401 | status,401   |
      | Not Found    | GET    | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2ba/invitation-groups | NA            | NA        | NA       | 404        | Primary_Deal_Schema_404     | error,Not Found           |