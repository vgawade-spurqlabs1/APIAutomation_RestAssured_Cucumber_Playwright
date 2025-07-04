Feature: User Information Invitation Status API Validation

  @api
  Scenario Outline: Validate GET User Information Invitation Status API Response for "<scenarioName>" Scenario
    When User sends "<method>" request to "<url>" with headers "<headers>" and query file "<queryFile>" and body file "<bodyFile>"
    Then User verifies the response status code is <statusCode>
    And User verifies the response body matches JSON schema "<schemaFile>"
    Then User verifies fields in response: "<contentType>" with content type "<fields>"
    Examples:
      | scenarioName      | method | url                                                                                                                  | headers        | queryFile | bodyFile | statusCode | schemaFile                                    | contentType | fields                       |
      | Valid             | GET    | /api/v1/loan-syndications/20edfa05-4c37-4086-ba5e-05be51bd8e32/investors/72eb8dcd-de99-4100-ac9d-968044b3638f/users  | NA             | NA        | NA       | 200        | User_Information_Invitation_Status_Schema_200 | json        | [0].invitationStatus,INVITED |
      | Invalid ID format | GET    | /api/v1/loan-syndications/20edfa05-4c37-4086-ba5e-05be51bd8e32_/investors/72eb8dcd-de99-4100-ac9d-968044b3638f/users | NA             | NA        | NA       | 400        | User_Information_Invitation_Status_Schema_400 | json        | error,Illegal Argument       |
      | Unauthorized      | GET    | /api/v1/loan-syndications/20edfa05-4c37-4086-ba5e-05be51bd8e32/investors/72eb8dcd-de99-4100-ac9d-968044b3638f/users  | InvalidHeaders | NA        | NA       | 401        | NA                                            | text        | Jwt is expired               |
      | Forbidden         | GET    | /api/v1/loan-syndications/20edfa05-4c37-4086-ba5e-05be51bd8e32/investors/72eb8dcd-de99-4100-ac9d-968044b3638f/users  | InvestorToken  | NA        | NA       | 403        | User_Information_Invitation_Status_Schema_403 | json        | error,Unauthorized action    |
      | Not Found         | GET    | /api/v1/loan-syndications/20edfa05-4c37-4086-ba5e-05be51bd8e322/investors/72eb8dcd-de99-4100-ac9d-968044b3638f/users | NA             | NA        | NA       | 404        | User_Information_Invitation_Status_Schema_404 | json        | error,Not Found              |