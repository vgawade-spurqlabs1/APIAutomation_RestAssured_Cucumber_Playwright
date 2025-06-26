Feature: Arranger API Validation

  @api
  Scenario Outline: Validate GET Arranger API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName      | method | url                                                                       | headers        | queryFile | bodyFile | statusCode | schemaFile          | contentType | fields                                                                            |
      | Valid             | GET    | /api/v1/loan-syndications/b83b5cb2-a43b-47d8-8f81-318c57529386/arrangers  | NA             | NA        | NA       | 200        | Arranger_Schema_200 | json        | mpId,[a94a3a08-ba9a-4f0a-8860-e5ee4496c5e1, 5dbf6c9e-dfcd-451b-a638-5756882b1ac8] |
      | Invalid ID format | GET    | /api/v1/loan-syndications/b83b5cb2-a43b-47d8-8f81-318c57529386=/arrangers | NA             | NA        | NA       | 400        | Arranger_Schema_400 | json        | error,Illegal Argument                                                            |
      | Unauthorized      | GET    | /api/v1/loan-syndications/b83b5cb2-a43b-47d8-8f81-318c57529386/arrangers  | InvalidHeaders | NA        | NA       | 401        | NA                  | text        | Jwt is expired                                                                    |
      | Forbidden         | GET    | /api/v1/loan-syndications/b83b5cb2-a43b-47d8-8f81-318c57529386/arrangers  | InvestorToken  | NA        | NA       | 403        | Arranger_Schema_403 | json        | error,Unauthorized action                                                         |
      | Not Found         | GET    | /api/v1/loan-syndications/b83b5cb2-a43b-47d8-8f81-318c57529386/arrangers  | NA             | NA        | NA       | 404        | Arranger_Schema_404 | json        | error,Not Found                                                                   |