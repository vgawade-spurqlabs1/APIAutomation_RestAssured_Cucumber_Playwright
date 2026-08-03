Feature: Partial Update Booking API Validation

  @api @createBooking
  Scenario Outline: Validate PATCH Partial Update Booking API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName                       | method | url                      | headers            | queryFile | bodyFile                           | statusCode | schemaFile             | contentType | fields                                    |
      | Partial Update Booking With Auth   | PATCH  | /booking/{bookingId}     | AuthTokenHeader    | NA        | PartialUpdateBooking_Request_200   | 200        | GetBooking_Schema_200  | json        | firstname=Updated;lastname=Name           |
      | Partial Update Booking No Auth     | PATCH  | /booking/{bookingId}     | NoAuthHeader       | NA        | PartialUpdateBooking_Request_200   | 403        | NA                     | NA          | NA                                        |
