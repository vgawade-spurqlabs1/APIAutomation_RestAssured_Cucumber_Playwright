package org.Spurqlabs.Core;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;
import org.Spurqlabs.Utils.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.Spurqlabs.Utils.FrameworkConfigReader.getFrameworkConfig;

/**
 * Cucumber hooks for Restful Booker API tests.
 * Sets up auth token and initial booking data before test execution.
 */
public class Hooks extends TestContext {

    static Map<String, String> headers = new HashMap<>();

    /**
     * Runs once before all scenarios.
     * 1. Generates auth token via POST /auth
     * 2. Creates an initial booking for test data availability
     */
    @BeforeAll
    public static void executeSetupProcess() throws IOException {
        // Step 1: Generate auth token
        String token = TokenManager.getToken();
        BookingDetailsManager.put("token", token);
        headers.put("Content-Type", "application/json");
        headers.put("Cookie", "token=" + token);

        // Step 2: Create an initial booking for test data
        String baseUrl = getFrameworkConfig("BaseUrl");
        String createBookingBody = JsonFileReader.getJsonAsString(
                getFrameworkConfig("Request_Bodies") + "CreateBooking_Request_200.json");

        Response createResponse = APIUtility.sendRequest("POST", baseUrl + "/booking", headers, null, createBookingBody);

        if (createResponse.getStatusCode() == 200) {
            int bookingId = createResponse.path("bookingid");
            BookingDetailsManager.put("bookingId", String.valueOf(bookingId));
            System.out.println("✅ Initial booking created with ID: " + bookingId);
        } else {
            System.err.println("⚠️ Failed to create initial booking. Status: " + createResponse.getStatusCode());
        }
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        scenarioLogger = scenario;
        scenarioName = scenario.getName();
    }

    /**
     * Creates a fresh booking before scenarios tagged with @createBooking.
     * Useful for update/delete tests that need a known booking ID.
     */
    @Before("@createBooking")
    public void beforeScenarioCreateBooking() throws IOException {
        String token = TokenManager.getToken();
        headers.put("Content-Type", "application/json");
        headers.put("Cookie", "token=" + token);

        String baseUrl = getFrameworkConfig("BaseUrl");
        String createBookingBody = JsonFileReader.getJsonAsString(
                getFrameworkConfig("Request_Bodies") + "CreateBooking_Request_200.json");

        Response createResponse = APIUtility.sendRequest("POST", baseUrl + "/booking", headers, null, createBookingBody);

        if (createResponse.getStatusCode() == 200) {
            int bookingId = createResponse.path("bookingid");
            BookingDetailsManager.put("bookingId", String.valueOf(bookingId));
            System.out.println("✅ Fresh booking created for scenario with ID: " + bookingId);
        }
    }

    /**
     * Refreshes auth token before scenarios tagged with @auth.
     */
    @Before("@auth")
    public void beforeScenarioAuth() {
        String token = TokenManager.refreshToken();
        BookingDetailsManager.put("token", token);
    }

    @After
    public void afterScenario(io.cucumber.java.Scenario scenario) {
        boolean passed = !scenario.isFailed();
        ScenarioResultCollector.addResult(scenario.getName(), passed);
    }
}
