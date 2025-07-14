package org.Spurqlabs.Utils;

import org.json.JSONObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DealDetailsManager {
    private static JSONObject dealDetails;
    private static final String filePath = org.Spurqlabs.Utils.FrameworkConfigReader.getFrameworkConfig("DealDetails");

    static {
        try {
            String content = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
            dealDetails = new JSONObject(content);
        } catch (Exception e) {
            dealDetails = new JSONObject();
        }
    }

    public static synchronized void put(String key, Object value) {
        dealDetails.put(key, value);
        save();
    }

    public static synchronized Object get(String key) {
        return dealDetails.opt(key);
    }

    public static synchronized JSONObject getAll() {
        return dealDetails;
    }

    private static synchronized void save() {
        try {
            Files.write(Paths.get(filePath), dealDetails.toString(4).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

