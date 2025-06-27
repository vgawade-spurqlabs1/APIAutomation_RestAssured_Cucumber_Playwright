Feature: Trade Recap API Validation

  @api
  Scenario Outline: Validate GET Trade Recap API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName      | method | url                                                                              | headers        | queryFile | bodyFile | statusCode | schemaFile             | contentType | fields                                          |
      | Valid             | GET    | /api/v1/loan-tranche-responses/ae0328fb-5957-4238-b8cb-322f8a77fed0/trade-recap  | NA             | NA        | NA       | 200        | Trade_Recap_Schema_200 | json        | [0].userId,86804eb8-1258-48ee-9058-50dfeca4932c |
      | Invalid ID format | GET    | /api/v1/loan-tranche-responses/ae0328fb-5957-4238-b8cb-322f8a77fed0_/trade-recap | NA             | NA        | NA       | 400        | Trade_Recap_Schema_400 | json        | error,Illegal Argument                          |
      | Unauthorized      | GET    | /api/v1/loan-tranche-responses/ae0328fb-5957-4238-b8cb-322f8a77fed0/trade-recap  | InvalidHeaders | NA        | NA       | 401        | NA                     | text        | Jwt is expired                                  |
      | Forbidden         | GET    | /api/v1/loan-tranche-responses/ae0328fb-5957-4238-b8cb-322f8a77fed0/trade-recap  | InvestorToken  | NA        | NA       | 403        | Trade_Recap_Schema_403 | json        | error,Unauthorized action                       |
      | Not Found         | GET    | /api/v1/loan-tranche-responses/ae0328fb-5957-4238-b8cb-322f8a77fed02/trade-recap | NA             | NA        | NA       | 404        | Trade_Recap_Schema_404 | json        | error,Not Found                                 |