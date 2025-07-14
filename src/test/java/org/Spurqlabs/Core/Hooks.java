package org.Spurqlabs.Core;

import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;
import org.Spurqlabs.Utils.APIUtility;
import org.Spurqlabs.Utils.DealDetailsManager;
import org.Spurqlabs.Utils.JsonFileReader;
import org.Spurqlabs.Utils.TokenManager;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.Spurqlabs.Utils.FrameworkConfigReader.getFrameworkConfig;

public class Hooks extends TestContext {

    @BeforeAll
    public static void executeSetupProcess() throws IOException {

        String token = TokenManager.getToken();
        Map<String, String> headers = new HashMap<>();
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
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        scenarioLogger = scenario;
        scenarioName = scenario.getName();
    }
}
