Feature: Notification Send API Validation

  @api
  Scenario Outline: Validate POST Notification Send API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName   | method | url                       | headers        | queryFile | bodyFile                      | statusCode | schemaFile                   | contentType | fields                            |
      | Valid creation | POST   | /api/v1/notification/send | NA             | NA        | Notification_Send_Request_200 | 200        | Notification_Send_Schema_200 | NA          | message, Emails sent successfully |
#      | Bad Request    | POST   | /api/v1/notification/send | NA             | NA        | Notification_Send_Request_400 | 400        | Notification_Send_Schema_400 | json        | message,Provided data is invalid  |
      | Unauthorized   | POST   | /api/v1/notification/send | InvalidHeaders | NA        | Notification_Send_Request_200 | 401        | NA                           | text        | Jwt is expired                    |
#      | Forbidden          | POST   | /api/v1/notification/send | InvestorToken  | NA        | Notification_Send_Request_200 | 403        |                              |             |                                  |
#      | Duplicate resource | POST   | /api/v1/notification/send | InvestorToken  | NA        | Notification_Send_Request_200 | 409        |                              |             |                                  |
#      | Validation failed  | POST   | /api/v1/notification/send | InvestorToken  | NA        | Notification_Send_Request_200 | 422        |                              |             |                                  |
