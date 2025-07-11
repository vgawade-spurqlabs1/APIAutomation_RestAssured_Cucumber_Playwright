package org.Spurqlabs.Core;

import io.cucumber.java.Scenario;
import org.json.JSONObject;

import java.util.Dictionary;
import java.util.Hashtable;

public class TestContext {
    public static Scenario scenario;
    public static Dictionary<String, String> stringContext = new Hashtable<>();

    static JSONObject dealDetails = new JSONObject();
}
