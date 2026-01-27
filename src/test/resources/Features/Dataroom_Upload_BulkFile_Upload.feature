#Feature: Dataroom File Upload Bulk
#
#  @api
#  Scenario Outline: Validate POST Dataroom File Upload Bulk API Response for "<scenarioName>" Scenario
#    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
#    Then User verifies the response status code is <statusCode>
#    And User verifies the response body matches JSON schema "<schemaFile>"
#    Then User verifies fields in response: "<contentType>" with content type "<fields>"
#    Examples:
#      | scenarioName   | method | url                                     | headers        | queryFile | bodyFile                                    | statusCode | schemaFile                                 | contentType | fields         |
#      | Valid creation | POST   | /api/v1/documents/bulk-presigned-upload | NA             | NA        | Dataroom_Upload_BulkFile_Upload_Request_200 | 200        | Dataroom_Upload_BulkFile_Upload_Schema_200 | NA          | type, success  |
##      | Bad Request    | POST   | /api/v1/documents/bulk-presigned-upload | NA             | NA        | Dataroom_Upload_BulkFile_Upload_Request_400 | 400        | Dataroom_Upload_BulkFile_Upload_Schema_400 |             | type, error    |
#      | Unauthorized   | POST   | /api/v1/documents/bulk-presigned-upload | InvalidHeaders | NA        | Dataroom_Upload_BulkFile_Upload_Request_200 | 401        | NA                                         | text        | Jwt is expired |
##      | Forbidden      | POST   | /api/v1/documents/bulk-presigned-upload | InvestorToken  | NA        |  | 403        |                         |             |                |
##      | Duplicate resource | POST   | /api/v1/documents/bulk-presigned-upload  | InvestorToken  | NA        |  | 409        |                         |             |                           |
##      | Validation failed  | POST   | /api/v1/documents/bulk-presigned-upload  | InvestorToken  | NA        |  | 422        |                         |             |                           |
#
#  @api
#  Scenario Outline: Validate POST Dataroom File Upload Bulk Completion API Response for "<scenarioName>" Scenario
#    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
#    Then User verifies the response status code is <statusCode>
#    And User verifies the response body matches JSON schema "<schemaFile>"
#    Then User verifies fields in response: "<contentType>" with content type "<fields>"
#    Examples:
#      | scenarioName   | method | url                                      | headers        | queryFile | bodyFile                                               | statusCode | schemaFile                                            | contentType | fields         |
#      | Valid creation | POST   | /api/v1/documents/bulk-upload-completion | NA             | NA        | Dataroom_Upload_BulkFile_Upload_Completion_Request_200 | 200        | Dataroom_Upload_BulkFile_Upload_Completion_Schema_200 | NA          | type, success  |
##      | Bad Request    | POST   | /api/v1/documents/bulk-presigned-upload | NA             | NA        | Dataroom_Upload_BulkFile_Upload_Request_400 | 400        | Dataroom_Upload_BulkFile_Upload_Schema_400 |             | type, error    |
#      | Unauthorized   | POST   | /api/v1/documents/bulk-upload-completion | InvalidHeaders | NA        | Dataroom_Upload_BulkFile_Upload_Completion_Request_200 | 401        | NA                                                    | text        | Jwt is expired |
##      | Forbidden      | POST   | /api/v1/documents/bulk-presigned-upload | InvestorToken  | NA        |  | 403        |                         |             |                |
##      | Duplicate resource | POST   | /api/v1/documents/bulk-presigned-upload  | InvestorToken  | NA        |  | 409        |                         |             |                           |
##      | Validation failed  | POST   | /api/v1/documents/bulk-presigned-upload  | InvestorToken  | NA        |  | 422        |                         |             |                           |
#
#  @api
#  Scenario Outline: Validate POST Dataroom Activity Primary API Response for "<scenarioName>" Scenario
#    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
#    Then User verifies the response status code is <statusCode>
#    And User verifies the response body matches JSON schema "<schemaFile>"
#    Then User verifies fields in response: "<contentType>" with content type "<fields>"
#    Examples:
#      | scenarioName   | method | url                                    | headers        | queryFile      | bodyFile             | statusCode | schemaFile          | contentType | fields                       |
#      | Valid creation | POST   | /api/v2/dataroom/{dataRoomId}/activity | NA             | Activity_Query | Activity_Request_200 | 200        | Activity_Schema_200 | json        | data.data_room, {dataRoomId} |
##      | Bad Request    | POST   | /api/v2/dataroom/{dataRoomId}/activity | NA             | Activity_Query | Activity_Request_400 | 400        | Activity_Schema_400 | json        | type,error                                |
#      | Unauthorized   | POST   | /api/v2/dataroom/{dataRoomId}/activity | InvalidHeaders | Activity_Query | Activity_Request_200 | 401        | NA                  | text        | Jwt is expired               |
##      | Forbidden      | POST   | /api/v2/dataroom/{dataRoomId}/activity | InvestorToken  | Activity_Query | Activity_Request_200 | 403        | Activity_Schema_403 | json        | error,User not allowed to access dataroom |
##      | Duplicate resource | POST   | /api/v2/dataroom/{dataRoomId}/activity | NA             | Activity_Query | Activity_Request     | 409        |                     |             |                              |
##      | Validation failed  | POST   | /api/v2/dataroom/{dataRoomId}/activity | NA             | Activity_Query | Activity_Request     | 422        |                     |             |                              |
