Feature: Delete Booking API Validation

  @api @createBooking
  Scenario Outline: Validate DELETE Booking API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName                | method | url                      | headers            | queryFile | bodyFile | statusCode | schemaFile | contentType | fields |
      | Delete Booking With Auth    | DELETE | /booking/{bookingId}     | AuthTokenHeader    | NA        | NA       | 201        | NA         | NA          | NA     |
      | Delete Booking No Auth      | DELETE | /booking/{bookingId}     | NoAuthHeader       | NA        | NA       | 403        | NA         | NA          | NA     |
