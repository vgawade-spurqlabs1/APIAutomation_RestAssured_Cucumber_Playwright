Feature: Get Booking IDs API Validation

  @api
  Scenario Outline: Validate GET Booking IDs API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName             | method | url      | headers       | queryFile                   | bodyFile | statusCode | schemaFile                | contentType | fields |
      | Get All Booking IDs      | GET    | /booking | NoAuthHeader  | NA                          | NA       | 200        | GetBookingIds_Schema_200  | NA          | NA     |
      | Get Booking IDs By Name  | GET    | /booking | NoAuthHeader  | GetBookingIds_ByName_Query  | NA       | 200        | GetBookingIds_Schema_200  | NA          | NA     |
