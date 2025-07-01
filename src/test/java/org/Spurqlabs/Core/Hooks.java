package org.Spurqlabs.Core;

import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import org.Spurqlabs.Utils.TokenManager;

public class Hooks extends TestContext {
    @BeforeAll
    public static void beforeAll() {
        // Fetch and store the token globally before any scenario runs
        String token = TokenManager.getToken();
        System.out.println("[TokenManager] Global token fetched: " + token);
    }

    @Before
    public void beforeScenario(Scenario scenario1) {
        scenario = scenario1;
    }
    @Before("@setupPDeal") public void beforeRegressionScenario() {
        System.out.println("Setup only for @regression scenarios");
    }
}
