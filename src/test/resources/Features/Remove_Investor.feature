Feature: Remove Investor API Validation

  @api
  Scenario Outline: Validate DELETE Remove Investor API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<fields>"
    Examples:
      | scenarioName | method | url                                                                              | headers | queryFile | bodyFile | statusCode | schemaFile                 | fields                 |
#      | Valid deletion | DELETE | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b/invitation-groups | NA             | NA        | NA       | 200        | Invitation_Group_Schema_200 |                        |
      | Invalid ID   | DELETE | /api/v1/loan-syndications/988fb03a-f43c-4e12-a729-561c7ddad152/lenders/remove-mp | NA      | NA        | NA       | 400        | Remove_Investor_Schema_400 | error,Illegal Argument |
#      | Unauthorized   | DELETE | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b/invitation-groups | NA             | NA        | NA       | 401        | NA                          |                        |
#      | Not found      | DELETE | /api/v1/loan-syndications/975dcd58-0af4-4f84-8e66-425d7bb6ae2b/invitation-groups | InvalidHeaders | NA        | NA       | 404        | Primary_Deal_Schema_401     | status,401             |
