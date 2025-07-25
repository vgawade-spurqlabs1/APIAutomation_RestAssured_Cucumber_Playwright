package org.Spurqlabs.Steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.Spurqlabs.Core.TestContext;
import org.Spurqlabs.Utils.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

public class CommonSteps extends TestContext {
    private Response response;
    private String lastUrl;

    @When("User sends {string} request to {string} with headers {string} and query file {string} and body file {string}")
    public void user_sends_request_to_with_query_file_and_body_file(String method, String url, String headers, String queryFile, String bodyFile) throws IOException {
        String jsonString = Files.readString(Paths.get(FrameworkConfigReader.getFrameworkConfig("DealDetails")), StandardCharsets.UTF_8);
        JSONObject storedValues = new JSONObject(jsonString);

        Pattern urlPattern = Pattern.compile("\\{(\\w+)}");
        Matcher urlMatcher = urlPattern.matcher(url);
        while (urlMatcher.find()) {
            String key = urlMatcher.group(1);
            if (storedValues.has(key)) {
                url = url.replace("{" + key + "}", storedValues.getString(key));
            }
        }

        String fullUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") + url;
        this.lastUrl = url;

        Map<String, String> header = new HashMap<>();
        if (!"NA".equalsIgnoreCase(headers)) {
            header = JsonFileReader.getHeadersFromJson(FrameworkConfigReader.getFrameworkConfig("headers") + headers + ".json");
        } else {
            header.put("cookie", TokenManager.getToken());
        }

        Map<String, String> queryParams = new HashMap<>();
        if (!"NA".equalsIgnoreCase(queryFile)) {
            queryParams = JsonFileReader.getQueryParamsFromJson(FrameworkConfigReader.getFrameworkConfig("Query_Parameters") + queryFile + ".json");
            for (String key : queryParams.keySet()) {
                String value = queryParams.get(key);
                for (String storedKey : storedValues.keySet()) {
                    value = value.replace("{" + storedKey + "}", storedValues.getString(storedKey));
                }
                queryParams.put(key, value);
            }
        }

        Object requestBody = null;
        if (!"NA".equalsIgnoreCase(bodyFile)) {
            String bodyTemplate = JsonFileReader.getJsonAsString(
                    FrameworkConfigReader.getFrameworkConfig("Request_Bodies") + bodyFile + ".json");

            for (String key : storedValues.keySet()) {
                String placeholder = "{" + key + "}";
                if (bodyTemplate.contains(placeholder)) {
                    bodyTemplate = bodyTemplate.replace(placeholder, storedValues.getString(key));
                }
            }

            requestBody = bodyTemplate;
        }


        response = APIUtility.sendRequest(method, fullUrl, header, queryParams, requestBody);
        response.prettyPrint();
        TestContextLogger.scenarioLog("API", "Request sent: " + method + " " + fullUrl);

        if (scenarioName.contains("Create Notes") && response.getStatusCode() == 201) {
            DealDetailsManager.put("noteId", response.path("id"));
        }
        if (scenarioName.contains("Tranche Overview1") && response.getStatusCode() == 200) {
            DealDetailsManager.put("investorInterestID", response.path("trancheList[0].investorsInterests[0].id"));
        }
        if (scenarioName.contains("Permission of Folder") && response.getStatusCode() == 200) {
            DealDetailsManager.put("dataRoomRootFolderID", response.path("data.root_folder_id"));
        }
        if (scenarioName.contains("Folder Structure") && response.getStatusCode() == 200) {
            DealDetailsManager.put("dataRoomFolderId", response.path("data.folder_id"));
        }
        if (scenarioName.contains("Existing Folder Permission") && response.getStatusCode() == 200) {
            DealDetailsManager.put("dataRoomFileResourceID", response.path("data.resources[0].id"));
        }
        if (scenarioName.contains("Group Permission File") && response.getStatusCode() == 200) {
            DealDetailsManager.put("dataRoomDealTeamId", response.path("data.permissions[0].id"));
        }
        if (scenarioName.contains("Group Permission File") && response.getStatusCode() == 200) {
            DealDetailsManager.put("dataRoomAllInviteesId", response.path("data.permissions[1].id"));
        }
        if (scenarioName.contains("Data Room Document") && response.getStatusCode() == 200) {
            DealDetailsManager.put("dataRoomDocID", response.path("data.documentId"));
        }
        if (scenarioName.contains("DataRoom Create Group") && response.getStatusCode() == 200) {
            DealDetailsManager.put("dataRoomNewGroupId", response.path("data.id"));
        }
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
    public void userVerifiesFieldsInResponseWithContentType(String contentType, String fields) throws IOException {
        if (fields.equalsIgnoreCase("NA")) {
            String responseStr = response.getBody().asString().trim();
            if (!responseStr.equals("[]") && !responseStr.equals("{}")) {
                throw new AssertionError("Expected empty array [] or empty object {}, but got: " + responseStr);
            }
            return;
        }

        String jsonString = Files.readString(Paths.get(FrameworkConfigReader.getFrameworkConfig("DealDetails")), StandardCharsets.UTF_8);
        JSONObject storedValues = new JSONObject(jsonString);

        try {
            if ("json".equalsIgnoreCase(contentType)) {
                String responseStr = response.getBody().asString();
                JSONObject responseJson;

                if (responseStr.trim().startsWith("[")) {
                    JSONArray array = new JSONArray(responseStr);

                    if (array.length() > 0 && array.get(0) instanceof String) {
                        Set<String> responseSet = new HashSet<>();
                        for (int i = 0; i < array.length(); i++) {
                            responseSet.add(array.getString(i));
                        }

                        for (String val : fields.split(";")) {
                            String expected = val.trim();
                            for (String key : storedValues.keySet()) {
                                expected = expected.replace("{" + key + "}", storedValues.getString(key));
                            }

                            if (!responseSet.contains(expected)) {
                                throw new AssertionError("Expected value not found in array: " + expected);
                            }
                            TestContextLogger.scenarioLog("API", "Array item validated: " + expected);
                        }
                        return;
                    }

                    if (array.length() == 0) {
                        throw new AssertionError("Expected array to have at least one element, but it was empty.");
                    }

                    responseJson = array.getJSONObject(0);
                } else {
                    responseJson = new JSONObject(responseStr);
                }

                for (String pair : fields.split(";")) {
                    if (pair.trim().isEmpty()) continue;
                    String[] kv = pair.split(",", 2);
                    if (kv.length < 2) continue;

                    String path = kv[0].trim();
                    String expected = kv[1].trim();

                    for (String key : storedValues.keySet()) {
                        expected = expected.replace("{" + key + "}", storedValues.getString(key));
                    }

                    if (!path.contains(".")) {
                        boolean found = false;
                        for (String key : responseJson.keySet()) {
                            Object val = responseJson.get(key);
                            if (val instanceof JSONObject) {
                                JSONObject nested = (JSONObject) val;
                                if (nested.has(path)) {
                                    path = key + "." + path;
                                    found = true;
                                    break;
                                }
                            } else if (key.equals(path)) {
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            throw new AssertionError("Unable to resolve key in JSON: " + path);
                        }
                    }

                    if ("null".equalsIgnoreCase(expected)) {
                        response.then().body(path, org.hamcrest.Matchers.nullValue());
                    } else {
                        Object actualValue = response.jsonPath().get(path);
                        if (actualValue instanceof List) {
                            response.then().body(path, org.hamcrest.Matchers.hasItem(expected));
                        } else {
                            Object expectedConverted = expected;
                            try {
                                if (actualValue instanceof Integer) {
                                    expectedConverted = Integer.parseInt(expected);
                                } else if (actualValue instanceof Long) {
                                    expectedConverted = Long.parseLong(expected);
                                } else if (actualValue instanceof Boolean) {
                                    expectedConverted = Boolean.parseBoolean(expected);
                                }
                            } catch (Exception ignored) {
                            }

                            response.then().body(path, equalTo(expectedConverted));
                        }
                    }

                    TestContextLogger.scenarioLog("API", "Validated: " + path + " = " + expected);
                }

            } else if ("text".equalsIgnoreCase(contentType)) {
                String responseBody = response.getBody().asString();
                for (String value : fields.split(";")) {
                    if (value.trim().isEmpty()) continue;
                    String expected = value.trim();
                    for (String key : storedValues.keySet()) {
                        expected = expected.replace("{" + key + "}", storedValues.getString(key));
                    }

                    if (!responseBody.contains(expected)) {
                        throw new AssertionError("Expected text not found: " + expected);
                    }
                    TestContextLogger.scenarioLog("API", "Text found: " + expected);
                }

            } else {
                TestContextLogger.scenarioLog("API", "Unsupported content type: " + contentType);
            }

        } catch (AssertionError | Exception e) {
            TestContextLogger.scenarioLog("API", "Validation failed: " + e.getMessage());
            throw e;
        }

        try {
            if (lastUrl != null && lastUrl.contains("/notes")) {
                JSONArray arr = new JSONArray(response.getBody().asString().trim());
                if (!arr.isEmpty()) {
                    String noteId = arr.getJSONObject(0).optString("id", null);
                    if (noteId != null) {
                        String path = FrameworkConfigReader.getFrameworkConfig("DealDetails");
                        JSONObject obj = new JSONObject(Files.readString(Paths.get(path), StandardCharsets.UTF_8));
                        obj.put("noteId", noteId);
                        Files.write(Paths.get(path), obj.toString(4).getBytes(StandardCharsets.UTF_8));
                    }
                }
            }
        } catch (Exception e) {
            TestContextLogger.scenarioLog("API", "Note ID extract failed: " + e.getMessage());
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
