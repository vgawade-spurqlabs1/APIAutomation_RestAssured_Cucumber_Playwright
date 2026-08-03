Feature: Update Booking API Validation

  @api @createBooking
  Scenario Outline: Validate PUT Update Booking API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName                | method | url                      | headers            | queryFile | bodyFile                    | statusCode | schemaFile             | contentType | fields                                  |
      | Update Booking With Auth    | PUT    | /booking/{bookingId}     | AuthTokenHeader    | NA        | UpdateBooking_Request_200   | 200        | GetBooking_Schema_200  | json        | firstname=James;lastname=Brown          |
      | Update Booking No Auth      | PUT    | /booking/{bookingId}     | NoAuthHeader       | NA        | UpdateBooking_Request_200   | 403        | NA                     | NA          | NA                                      |
      | Update Booking Invalid Auth | PUT    | /booking/{bookingId}     | InvalidAuthHeader  | NA        | UpdateBooking_Request_200   | 403        | NA                     | NA          | NA                                      |
