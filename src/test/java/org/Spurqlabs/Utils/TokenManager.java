package org.Spurqlabs.Utils;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * TokenManager for Restful Booker API.
 * Generates auth tokens via POST /auth (simple REST call).
 * No browser automation required.
 */
public class TokenManager {
    private static final ThreadLocal<String> tokenThreadLocal = new ThreadLocal<>();

    /**
     * Get a valid auth token. Generates one if not already available.
     */
    public static String getToken() {
        String token = tokenThreadLocal.get();
        if (token == null || token.isEmpty()) {
            token = generateAuthToken();
            tokenThreadLocal.set(token);
        }
        return token;
    }

    /**
     * Force refresh the token by calling POST /auth.
     */
    public static String refreshToken() {
        String token = generateAuthToken();
        tokenThreadLocal.set(token);
        return token;
    }

    /**
     * Generate auth token via REST API call to POST /auth.
     */
    private static String generateAuthToken() {
        String baseUrl = FrameworkConfigReader.getFrameworkConfig("BaseUrl");
        String username = FrameworkConfigReader.getFrameworkConfig("AuthUsername");
        String password = FrameworkConfigReader.getFrameworkConfig("AuthPassword");

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(body)
                .post(baseUrl + "/auth");

        if (response.getStatusCode() == 200 && response.path("token") != null) {
            String token = response.path("token");
            System.out.println("✅ Auth token generated successfully: " + token);
            return token;
        } else {
            throw new RuntimeException("❗ Failed to generate auth token. Status: "
                    + response.getStatusCode() + ", Body: " + response.getBody().asString());
        }
    }
}
