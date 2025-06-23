package org.Spurqlabs.Steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.Spurqlabs.Utils.*;

import java.io.IOException;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

public class CommonSteps {
    private Response response;

    @When("User sends {string} request to {string} with headers {string} and query file {string} and body file {string}")
    public void user_sends_request_to_with_query_file_and_body_file(String method, String url, String headers, String queryFile, String bodyFile) throws IOException {
        // Combine baseUrl and endpoint
        String fullUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") + url;

        // By default, use a valid token from TokenManager
        String token = TokenManager.getToken();

        Map<String, String> header = new java.util.HashMap<>();
        header.put("cookie", token); // Change to 'Authorization' if your API expects Bearer

        Map<String, Object> queryParams = null;
        if (!"NA".equalsIgnoreCase(queryFile)) {
            queryParams = (Map) JsonFileReader.getQueryParamsFromJson(FrameworkConfigReader.getFrameworkConfig("Query_Parameters") + queryFile + ".json");
        }

        Object requestBody = null;
        if (!"NA".equalsIgnoreCase(bodyFile)) {
            requestBody = JsonFileReader.getJsonAsString(FrameworkConfigReader.getFrameworkConfig("Request_Bodies") + bodyFile + ".json");
        }

        response = APIUtility.sendRequest(method, fullUrl, header, queryParams, requestBody);
        response.prettyPrint();
        TestContextLogger.scenarioLog("API", "Request sent: " + method + " " + fullUrl);

    }

    @Then("User verifies the response status code is {int}")
    public void userVerifiesTheResponseStatusCodeIsStatusCode(int statusCode) {
        response.then().statusCode(statusCode);
        TestContextLogger.scenarioLog("API", "Response status code: " + statusCode);
    }

    @And("User verifies the response body matches JSON schema {string}")
    public void userVerifiesTheResponseBodyMatchesJSONSchema(String schemaFile) {
        String schemaPath = "Schema/" + schemaFile + ".json";
        response.then().assertThat().body(matchesJsonSchemaInClasspath(schemaPath));
        TestContextLogger.scenarioLog("API", "Response body matches schema");
    }

    @And("User verifies field {string} has value {string}")
    public void userVerifiesFieldHasValue(String jsonPath, String expectedValue) {
        response.then().body(jsonPath, equalTo(expectedValue));
        TestContextLogger.scenarioLog("API", "Field " + jsonPath + " has value: " + expectedValue);
    }

    @Then("User verifies fields in response: {string}")
    public void userVerifiesFieldsInResponse(String fields) {
        if (fields == null || fields.trim().isEmpty()) return; // No assertions needed
        String[] pairs = fields.split(";");
        for (String pair : pairs) {
            String[] kv = pair.split(",", 2);
            String jsonPath = kv[0].trim();
            String expectedValue = kv[1].trim();
            response.then().body(jsonPath, equalTo(expectedValue));
            TestContextLogger.scenarioLog("API", "Field " + jsonPath + " has value: " + expectedValue);
        }
    }
}