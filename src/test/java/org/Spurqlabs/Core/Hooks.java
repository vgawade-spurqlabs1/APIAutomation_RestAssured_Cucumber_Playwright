package org.Spurqlabs.Core;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;
import org.Spurqlabs.Utils.*;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import static org.Spurqlabs.Utils.FrameworkConfigReader.getFrameworkConfig;

public class Hooks extends TestContext {

    static Map<String, String> headers = new HashMap<>();

    @BeforeAll
    public static void executeSetupProcess() throws IOException {

        String token = TokenManager.getToken();

        headers.put("cookie", token);

        // Step 1: Create Draft
        String draftMethod = getFrameworkConfig("DraftMethod");
        String draftUrl = getFrameworkConfig("BaseUrl") + getFrameworkConfig("DraftUrl");
        Object draftRequestBody = JsonFileReader.getJsonAsString(getFrameworkConfig("Request_Bodies") + getFrameworkConfig("DraftRequestBody"));
        Response draftResponse = APIUtility.sendRequest(draftMethod, draftUrl, headers, null, draftRequestBody);
        String locationId = draftResponse.getHeader("Location");
        // Step 2: Primary Setup
        String primarySetupMethod = getFrameworkConfig("PrimarySetupMethod");
        String primarySetupUrl = getFrameworkConfig("BaseUrl") + getFrameworkConfig("PrimarySetupUrl").replace("{locationId}", locationId);

        String primarySetupRequestBodyStr = JsonFileReader.getJsonAsString(getFrameworkConfig("Request_Bodies") + getFrameworkConfig("PrimarySetupRequestBody"));

        JSONObject primarySetupRequestBodyJson = new JSONObject(primarySetupRequestBodyStr);
        String newBorrowerName = "NewBorrower_" + System.currentTimeMillis();
        primarySetupRequestBodyJson.put("borrowerName", newBorrowerName);

        APIUtility.sendRequest(primarySetupMethod, primarySetupUrl, headers, null, primarySetupRequestBodyJson.toString());

        // Step 3: Get Deals
        String getDealsMethod = getFrameworkConfig("GetDealsMethod");
        String getDealsUrl = getFrameworkConfig("BaseUrl") + getFrameworkConfig("GetDealsUrl") + newBorrowerName;

        Response getDealsResponse = APIUtility.sendRequest(getDealsMethod, getDealsUrl, headers, null, null);
        DealDetailsManager.put("dealId", getDealsResponse.path("result[0].id"));
        DealDetailsManager.put("borrowerName", getDealsResponse.path("result[0].borrowerName"));
        DealDetailsManager.put("trancheId", getDealsResponse.path("result[0].tranches[0].id"));
        DealDetailsManager.put("investorId", getDealsResponse.path("result[0].tranches[0].trancheResponses[0].investorId"));
        DealDetailsManager.put("arrangerEmail", getDealsResponse.path("result[0].arrangers[0].arrangerEmailId"));
        DealDetailsManager.put("lenderMpid", getDealsResponse.path("result[0].lenders[0].lenderMp.id"));
        DealDetailsManager.put("dataRoomId", getDealsResponse.path("result[0].dataRoomId"));
        DealDetailsManager.put("trancheResponseId", getDealsResponse.path("result[0].tranches[0].trancheResponses[0].id"));
        DealDetailsManager.put("ndaDocId", getDealsResponse.path("result[0].ndaDocId"));
        DealDetailsManager.put("dealCreatorMpId", getDealsResponse.path("result[0].mpId"));
        DealDetailsManager.put("dealCreatorUserId", getDealsResponse.path("result[0].userId"));
        DealDetailsManager.put("investor2Id", getDealsResponse.path("result[0].lenders[1].id"));
        DealDetailsManager.put("investor1MpId", getDealsResponse.path("result[0].lenders[0].lenderMpId"));
        DealDetailsManager.put("investor1LendersId", getDealsResponse.path("result[0].lenders[0].id"));

    }

    @Before
    public void beforeScenario(Scenario scenario) {
        scenarioLogger = scenario;
        scenarioName = scenario.getName();
    }

    @Before("@removeInvestor")
    public void beforeScenarioRemoveInvestor() throws IOException {

        String getDealsMethod = getFrameworkConfig("GetDealsMethod");
        String jsonString = Files.readString(Paths.get(FrameworkConfigReader.getFrameworkConfig("DealDetails")), StandardCharsets.UTF_8);
        JSONObject storedValues = new JSONObject(jsonString);

        String getDealsUrl = getFrameworkConfig("BaseUrl") + getFrameworkConfig("GetDealsUrl") + storedValues.getString("borrowerName");

        Response getDealsResponse = APIUtility.sendRequest(getDealsMethod, getDealsUrl, headers, null, null);
        DealDetailsManager.put("newAddedLenderMpId", getDealsResponse.path("result[0].lenders[2].lenderMp.id"));

    }

    @Before("@setUpDeal")
    public void beforeScenarioSetUpDeal() throws IOException {

        // Step 1: Create Draft
        String draftMethod = getFrameworkConfig("DraftMethod");
        String draftUrl = getFrameworkConfig("BaseUrl") + getFrameworkConfig("DraftUrl");
        Object draftRequestBody = JsonFileReader.getJsonAsString(getFrameworkConfig("Request_Bodies") + getFrameworkConfig("DraftRequestBody"));
        Response draftResponse = APIUtility.sendRequest(draftMethod, draftUrl, headers, null, draftRequestBody);
        DealDetailsManager.put("locationId", draftResponse.getHeader("Location"));
    }

    @Before("@uploadDoc")
    public void beforeScenarioUploadDoc() {

        // Upload Document
        String uploadDocUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") +
                FrameworkConfigReader.getFrameworkConfig("UploadDocUrl");

        String filePath = FrameworkConfigReader.getFrameworkConfig("Files_Path") +
                FrameworkConfigReader.getFrameworkConfig("UploadFileName");

        Map<String, Object> multipartParams = new HashMap<>();
        multipartParams.put("fileBody", new File(filePath));
        multipartParams.put("fileName", FrameworkConfigReader.getFrameworkConfig("UploadFileName"));

        Response uploadDocResponse = APIUtility.sendMultipartRequest(uploadDocUrl, headers, multipartParams);
        DealDetailsManager.put("documentId", uploadDocResponse.path("data.documentId"));

    }

    @Before("@GetFolderPermission")
    public void beforeScenarioGetFolderPermission() throws IOException {
        String method = getFrameworkConfig("GetFolderPermissionMethod");
        String url = getFrameworkConfig("GetFolderPermissionUrl");

        JSONObject stored = new JSONObject(Files.readString(
                Paths.get(FrameworkConfigReader.getFrameworkConfig("DealDetails")),
                StandardCharsets.UTF_8));

        for (String key : stored.keySet())
            url = url.replace("{" + key + "}", stored.getString(key));

        String mainUrl = getFrameworkConfig("BaseUrl") + url;

        Response res = APIUtility.sendRequest(method, mainUrl, headers, null, null);
        DealDetailsManager.put("dataRoomFileResourceID", res.path("data.resources[0].id"));
    }


    @After
    public void afterScenario(io.cucumber.java.Scenario scenario) {
        boolean passed = !scenario.isFailed();
        ScenarioResultCollector.addResult(scenario.getName(), passed);
    }

    @Before("@onlyDraftDeal")
    public void createDraftOnlyForThisScenario() throws IOException {

        String token = TokenManager.getToken();
        headers.put("cookie", token);

        String draftMethod = getFrameworkConfig("DraftMethod");
        String draftUrl = getFrameworkConfig("BaseUrl") + getFrameworkConfig("DraftUrl");

        Object draftRequestBody = JsonFileReader.getJsonAsString(
                getFrameworkConfig("Request_Bodies") + getFrameworkConfig("DraftRequestBody"));

        Response draftResponse = APIUtility.sendRequest(
                draftMethod, draftUrl, headers, null, draftRequestBody);

        String locationId = draftResponse.getHeader("Location");

        DealDetailsManager.put("draftLocationId", locationId);
    }


}
