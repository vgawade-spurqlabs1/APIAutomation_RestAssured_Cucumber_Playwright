Feature: Get Booking API Validation

  @api
  Scenario Outline: Validate GET Booking API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName          | method | url                      | headers       | queryFile | bodyFile | statusCode | schemaFile             | contentType | fields                            |
      | Get Booking Valid ID  | GET    | /booking/{bookingId}     | NoAuthHeader  | NA        | NA       | 200        | GetBooking_Schema_200  | json        | firstname=Jim;lastname=Brown      |
      | Get Booking Invalid   | GET    | /booking/99999999        | NoAuthHeader  | NA        | NA       | 404        | NA                     | NA          | NA                                |
