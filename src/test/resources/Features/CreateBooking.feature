Feature: Create Booking API Validation

  @api
  Scenario Outline: Validate POST Create Booking API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName           | method | url      | headers       | queryFile | bodyFile                         | statusCode | schemaFile                | contentType | fields                                           |
      | Create Booking Valid   | POST   | /booking | NoAuthHeader  | NA        | CreateBooking_Request_200        | 200        | CreateBooking_Schema_200  | json        | booking.firstname=Jim;booking.lastname=Brown      |
      | Create Booking Missing | POST   | /booking | NoAuthHeader  | NA        | CreateBooking_Request_MissingFields | 500     | NA                        | NA          | NA                                               |
