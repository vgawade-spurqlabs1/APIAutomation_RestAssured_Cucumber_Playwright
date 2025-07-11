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
    public static void executeSetupProcess() throws IOException {

        String token = TokenManager.getToken();
        Map<String, String> headers = new HashMap<>();
        headers.put("cookie", token);

        // Step 1: Create Draft
        String draftMethod = FrameworkConfigReader.getFrameworkConfig("DraftMethod");
        String draftUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") +
                FrameworkConfigReader.getFrameworkConfig("DraftUrl");
        Object draftRequestBody = JsonFileReader.getJsonAsString(
                FrameworkConfigReader.getFrameworkConfig("Request_Bodies") +
                        FrameworkConfigReader.getFrameworkConfig("DraftRequestBody"));

        Response draftResponse = APIUtility.sendRequest(draftMethod, draftUrl, headers, null, draftRequestBody);
        String locationId = draftResponse.getHeader("Location");

        // Step 2: Primary Setup
        String primarySetupMethod = FrameworkConfigReader.getFrameworkConfig("PrimarySetupMethod");
        String primarySetupUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") +
                FrameworkConfigReader.getFrameworkConfig("PrimarySetupUrl").replace("{locationId}", locationId);

        String primarySetupRequestBodyStr = JsonFileReader.getJsonAsString(
                FrameworkConfigReader.getFrameworkConfig("Request_Bodies") +
                        FrameworkConfigReader.getFrameworkConfig("PrimarySetupRequestBody"));

        JSONObject primarySetupRequestBodyJson = new JSONObject(primarySetupRequestBodyStr);
        String newBorrowerName = "NewBorrower_" + System.currentTimeMillis();
        primarySetupRequestBodyJson.put("borrowerName", newBorrowerName);

        APIUtility.sendRequest(primarySetupMethod, primarySetupUrl, headers, null, primarySetupRequestBodyJson.toString());


        // Step 3: Get Deals
        String getDealsMethod = FrameworkConfigReader.getFrameworkConfig("GetDealsMethod");
        String getDealsUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl") +
                FrameworkConfigReader.getFrameworkConfig("GetDealsUrl") + newBorrowerName;

        Response getDealsResponse = APIUtility.sendRequest(getDealsMethod, getDealsUrl, headers, null, null);
        dealDetails.put("dealId", (Object) getDealsResponse.path("result[0].id"));
        dealDetails.put("borrowerName", (Object) getDealsResponse.path("result[0].borrowerName"));
        dealDetails.put("trancheId",(Object) getDealsResponse.path("result[0].tranches[0].id"));
        dealDetails.put("investorId",(Object) getDealsResponse.path("result[0].tranches[0].trancheResponses[0].investorId"));
        dealDetails.put("arrangerEmail",(Object) getDealsResponse.path("result[0].arrangers[0].arrangerEmailId"));
        dealDetails.put("lenderMpid",(Object) getDealsResponse.path("result[0].lenders[0].lenderMp.id"));
        dealDetails.put("dataRoomId",(Object) getDealsResponse.path("result[0].dataRoomId"));
        dealDetails.put("trancheResponseId",(Object) getDealsResponse.path("result[0].tranches[0].trancheResponses[0].id"));
        dealDetails.put("ndaDocId", (Object) getDealsResponse.path("result[0].ndaDocId"));
        dealDetails.put("dealCreatorMpId", (Object) getDealsResponse.path("result[0].mpId"));
        dealDetails.put("dealCreatorUserId",(Object) getDealsResponse.path("result[0].userId"));
        dealDetails.put("investor2Id",(Object) getDealsResponse.path("result[0].lenders[1].id"));
        dealDetails.put("investor1MpId",(Object) getDealsResponse.path("result[0].lenders[0].lenderMpId"));

        //  Write Ids in Json File
        JsonFileReader.updateJsonFile(FrameworkConfigReader.getFrameworkConfig("DealDetails"), dealDetails);
    }


    @Before
    public void beforeScenario(Scenario scenario1) {
        scenario = scenario1;
    }

}
