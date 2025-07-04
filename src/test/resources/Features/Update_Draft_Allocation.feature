Feature: Update Draft Allocation API Validation

  @api
  Scenario Outline: Validate PUT Update Draft Allocation API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName  | method | url                                                                                     | headers        | queryFile | bodyFile                        | statusCode | schemaFile                         | contentType | fields                    |
      | Valid update  | PUT    | /api/v1/loan-tranche-responses/ae0328fb-5957-4238-b8cb-322f8a77fed0/update-by-arranger  | NA             | NA        | Update_Draft_Allocation_Request | 200        | NA                                 | NA          |                           |
      | Invalid input | PUT    | /api/v1/loan-tranche-responses/ae0328fb-5957-4238-b8cb-322f8a77fed0_/update-by-arranger | NA             | NA        | Update_Draft_Allocation_Request | 400        | Update_Draft_Allocation_Schema_400 | json        | error, Illegal Argument   |
      | Unauthorized  | PUT    | /api/v1/loan-tranche-responses/ae0328fb-5957-4238-b8cb-322f8a77fed0/update-by-arranger  | InvalidHeaders | NA        | Update_Draft_Allocation_Request | 401        | NA                                 | text        | Jwt is expired            |
      | Forbidden     | PUT    | /api/v1/loan-tranche-responses/ae0328fb-5957-4238-b8cb-322f8a77fed0/update-by-arranger  | InvestorToken  | NA        | Update_Draft_Allocation_Request | 403        | Update_Draft_Allocation_Schema_403 | json        | error,Unauthorized action |
      | Not Found     | PUT    | /api/v1/loan-tranche-responses/ae0328fb-5957-4238-b8cb-322f8a77fed02/update-by-arranger | NA             | NA        | Update_Draft_Allocation_Request | 404        | Update_Draft_Allocation_Schema_404 | json        | error,Not Found           |