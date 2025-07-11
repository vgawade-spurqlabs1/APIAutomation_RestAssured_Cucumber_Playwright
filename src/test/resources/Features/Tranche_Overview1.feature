Feature: Tranche Overview1 API Validation

  @api
  Scenario Outline: Validate GET Tranche Overview1 API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName      | method | url                                                   | headers        | queryFile | bodyFile | statusCode | schemaFile                   | contentType | fields                                           |
      | Valid             | GET    | /api/v1/loan-syndications/{dealId}/tranches-overview  | NA             | NA        | NA       | 200        | Tranche_Overview1_Schema_200 | json        | trancheList[0].investorsInterests[0].mpId,{dealCreatorMpId} |
      | Invalid ID format | GET    | /api/v1/loan-syndications/{dealId}_/tranches-overview | NA             | NA        | NA       | 400        | Tranche_Overview1_Schema_400 | json        | error,Illegal Argument                           |
      | Unauthorized      | GET    | /api/v1/loan-syndications/{dealId}/tranches-overview  | InvalidHeaders | NA        | NA       | 401        | NA                           | text        | Jwt is expired                                   |
      | Forbidden         | GET    | /api/v1/loan-syndications/{dealId}/tranches-overview  | InvestorToken  | NA        | NA       | 403        | Tranche_Overview1_Schema_403 | json        | error,Unauthorized action                        |
      | Not Found         | GET    | /api/v1/loan-syndications/{dealId}2/tranches-overview | NA             | NA        | NA       | 404        | Tranche_Overview1_Schema_404 | json        | error,Not Found                                  |