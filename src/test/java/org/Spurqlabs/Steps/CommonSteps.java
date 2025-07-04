package org.Spurqlabs.Steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.Spurqlabs.Core.TestContext;
import org.Spurqlabs.Utils.*;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

public class CommonSteps {
    private Response response;

    @When("User sends {string} request to {string} with headers {string} and query file {string} and body file {string}")
    public void user_sends_request_to_with_query_file_and_body_file(String method, String url, String headers, String queryFile, String bodyFile) throws IOException {

        String jsonString = Files.readString(Paths.get(FrameworkConfigReader.getFrameworkConfig("DealDetails")), StandardCharsets.UTF_8);
        JSONObject storedValues = new JSONObject(jsonString);


        Pattern pattern = Pattern.compile("\\{(\\w+)}");
        Matcher matcher = pattern.matcher(url);
        while (matcher.find()) {
            String key = matcher.group(1);
            if (storedValues.has(key)) {
                url = url.replace("{" + key + "}", storedValues.getString(key));
            }
        }

        String fullUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") + url;

        Map<String, String> header = new HashMap<>();
        if (!"NA".equalsIgnoreCase(headers)) {
            header = JsonFileReader.getHeadersFromJson(FrameworkConfigReader.getFrameworkConfig("headers") + headers + ".json");
        } else {
            header.put("cookie", TokenManager.getToken());
        }

        Map<String, String> queryParams = new HashMap<>();
        if (!"NA".equalsIgnoreCase(queryFile)) {
            queryParams = JsonFileReader.getQueryParamsFromJson(FrameworkConfigReader.getFrameworkConfig("Query_Parameters") + queryFile + ".json");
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

    @Then("User verifies the response body matches JSON schema {string}")
    public void userVerifiesTheResponseBodyMatchesJSONSchema(String schemaFile) {
        if (!"NA".equalsIgnoreCase(schemaFile)) {
            String schemaPath = "Schema/" + schemaFile + ".json";
            response.then().assertThat().body(matchesJsonSchemaInClasspath(schemaPath));
            TestContextLogger.scenarioLog("API", "Response body matches schema");
        } else {
            TestContextLogger.scenarioLog("API", "Response body does not have schema to validate");
        }
    }

    @Then("User verifies field {string} has value {string}")
    public void userVerifiesFieldHasValue(String jsonPath, String expectedValue) {
        response.then().body(jsonPath, equalTo(expectedValue));
        TestContextLogger.scenarioLog("API", "Field " + jsonPath + " has value: " + expectedValue);
    }

    @Then("User verifies fields in response: {string} with content type {string}")
    public void userVerifiesFieldsInResponseWithContentType(String contentType, String fields) {
        if (fields.equalsIgnoreCase("NA")) {
            TestContextLogger.scenarioLog("API", "No fields to validate in response");
            return;
        }

        try {
            if ("json".equalsIgnoreCase(contentType)) {
                String[] pairs = fields.split(";");
                for (String pair : pairs) {
                    if (pair.trim().isEmpty()) continue;
                    String[] kv = pair.split(",", 2);
                    if (kv.length < 2) {
                        TestContextLogger.scenarioLog("API", "Invalid field-value pair: " + pair);
                        continue;
                    }
                    String jsonPath = kv[0].trim();
                    String expectedValue = kv[1].trim();
                    if (jsonPath.isEmpty()) {
                        TestContextLogger.scenarioLog("API", "Empty JSON path in pair: " + pair);
                        continue;
                    }

                    if ("null".equalsIgnoreCase(expectedValue)) {
                        response.then().body(jsonPath, org.hamcrest.Matchers.nullValue());
                        TestContextLogger.scenarioLog("API", "JSON field " + jsonPath + " is null");
                    } else {
                        response.then().body(jsonPath, equalTo(expectedValue));
                        TestContextLogger.scenarioLog("API", "JSON field " + jsonPath + " has value: " + expectedValue);
                    }
                }

            } else if ("text".equalsIgnoreCase(contentType)) {
                String[] values = fields.split(";");
                String responseBody = response.getBody().asString();
                for (String value : values) {
                    String expected = value.trim();
                    if (expected.isEmpty()) continue;
                    if (!responseBody.contains(expected)) {
                        throw new AssertionError("Expected text not found: " + expected);
                    }
                    TestContextLogger.scenarioLog("API", "Response body contains text: " + expected);
                }

            } else {
                TestContextLogger.scenarioLog("API", "Unsupported content type: " + contentType);
            }

        } catch (AssertionError | Exception e) {
            TestContextLogger.scenarioLog("API", "Validation failed: " + e.getMessage());
            throw e;
        }
    }

    @When("User uploads file using {string} request to {string} with headers {string} and file {string} and fileName {string}")
    public void userUploadsFile(String method, String url, String headers, String filePath, String fileName) throws IOException {
        String fullUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") + url;

        Map<String, String> header = new HashMap<>();
        if (!"NA".equalsIgnoreCase(headers)) {
            header = JsonFileReader.getHeadersFromJson(FrameworkConfigReader.getFrameworkConfig("headers") + headers + ".json");
        } else {
            header.put("cookie", TokenManager.getToken());
        }

        File fileToUpload = null;
        if (!"NA".equalsIgnoreCase(filePath)) {
            fileToUpload = new File(FrameworkConfigReader.getFrameworkConfig("Files_Path") + filePath);
        }

        Map<String, Object> multipartParams = new HashMap<>();
        if (fileToUpload != null) {
            multipartParams.put("fileBody", fileToUpload);
        }
        multipartParams.put("fileName", fileName);

        response = APIUtility.sendMultipartRequest(fullUrl, header, multipartParams);
        response.prettyPrint();
        TestContextLogger.scenarioLog("API", "Request sent: " + method + " " + fullUrl);
    }

}