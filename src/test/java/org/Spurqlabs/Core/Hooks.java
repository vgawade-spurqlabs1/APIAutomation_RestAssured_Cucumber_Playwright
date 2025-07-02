package org.Spurqlabs.Core;

import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;
import org.Spurqlabs.Utils.*;
import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Optional;

import org.json.JSONArray;

public class Hooks extends TestContext {

    @BeforeAll
    public static void beforeAll() throws IOException {
        String token = TokenManager.getToken();


        String DraftMethod = FrameworkConfigReader.getFrameworkConfig("DraftMethod");
        String DraftUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") + FrameworkConfigReader.getFrameworkConfig("DraftUrl");
        Object DraftRequestBody = JsonFileReader.getJsonAsString(FrameworkConfigReader.getFrameworkConfig("Request_Bodies") + FrameworkConfigReader.getFrameworkConfig("DraftRequestBody"));

        Map<String, String> headers = new HashMap<>();
        headers.put("cookie", token);

        Response draftResponse = APIUtility.sendRequest(DraftMethod, DraftUrl, headers, null, DraftRequestBody);
        String locationId = draftResponse.getHeader("Location");


        String PrimarySetupMethod = FrameworkConfigReader.getFrameworkConfig("PrimarySetupMethod");
        String PrimarySetupUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") +
                FrameworkConfigReader.getFrameworkConfig("PrimarySetupUrl").replace("{locationId}", locationId);

        String requestBodyStr = JsonFileReader.getJsonAsString(
                FrameworkConfigReader.getFrameworkConfig("Request_Bodies") +
                        FrameworkConfigReader.getFrameworkConfig("PrimarySetupRequestBody")
        );

        JSONObject requestBodyJson = new JSONObject(requestBodyStr);
        String newBorrowerName = "NewBorrower_" + System.currentTimeMillis();
        requestBodyJson.put("borrowerName", newBorrowerName);

        headers.put("cookie", token);
        APIUtility.sendRequest(PrimarySetupMethod, PrimarySetupUrl, headers, null, requestBodyJson.toString());


        String getDealsMethod = FrameworkConfigReader.getFrameworkConfig("GetDealsMethod");
        String getDealsUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") +
                FrameworkConfigReader.getFrameworkConfig("GetDealsUrl") + newBorrowerName;

        Map<String, String> getHeaders = new HashMap<>();
        getHeaders.put("cookie", token);

        Response getDealsResponse = APIUtility.sendRequest(getDealsMethod, getDealsUrl, getHeaders, null, null);


        String dealId = getDealsResponse.path("result[0].id");
        String borrowerName = getDealsResponse.path("result[0].borrowerName");
        String trancheId = getDealsResponse.path("result[0].tranches[0].id");
        String investorId = getDealsResponse.path("result[0].tranches[0].trancheResponses[0].investorId");
        String arrangerEmail = getDealsResponse.path("result[0].arrangers[0].arrangerEmailId");


        JSONObject json = new JSONObject();
        json.put("dealId", dealId);
        json.put("borrowerName", borrowerName);
        json.put("trancheId", trancheId);
        json.put("investorId", investorId);
        json.put("arrangerEmail", arrangerEmail);


        try (FileWriter writer = new FileWriter(FrameworkConfigReader.getFrameworkConfig("DealDetails"))) {
            writer.write(json.toString(4));
        }
    }


    @Before
    public void beforeScenario(Scenario scenario1) {
        scenario = scenario1;
    }

    @Before("@setupdeal")
    public void createDealBeforeScenario() throws Exception {
        String url = FrameworkConfigReader.getFrameworkConfig("BaseUrl") + "/api/v1/loan-syndications";
        String body = JsonFileReader.getJsonAsString(FrameworkConfigReader.getFrameworkConfig("Request_Bodies") + "Primary_Setup_Request.json");

        Map<String, String> headers = new HashMap<>();
        headers.put("cookie", TokenManager.getToken());
        headers.put("Content-Type", "application/json");

        Response response = APIUtility.sendRequest("POST", url, headers, null, body);
        String dealId = response.jsonPath().getString("id");

        if (dealId == null || dealId.isEmpty()) {
            throw new RuntimeException("Deal ID was not generated in create deal response");
        }

        TestContext.stringContext.put("dealId", dealId);
    }
}
