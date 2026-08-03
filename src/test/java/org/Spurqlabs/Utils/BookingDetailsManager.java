package org.Spurqlabs.Utils;

import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Manages runtime booking test data.
 * Reads/writes BookingDetails.json for storing dynamic values like bookingId, token, etc.
 */
public class BookingDetailsManager {
    private static final String filePath = FrameworkConfigReader.getFrameworkConfig("BookingDetails");
    public static JSONObject bookingDetails;

    static {
        try {
            String content = Files.readString(Paths.get(filePath));
            bookingDetails = new JSONObject(content);
        } catch (Exception e) {
            bookingDetails = new JSONObject();
        }
    }

    public static synchronized void put(String key, Object value) {
        bookingDetails.put(key, value);
        save();
    }

    public static synchronized Object get(String key) {
        return bookingDetails.opt(key);
    }

    public static synchronized JSONObject getAll() {
        return bookingDetails;
    }

    private static synchronized void save() {
        try {
            Files.write(Paths.get(filePath), bookingDetails.toString(4).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Replace placeholders like {bookingId}, {token} in a string
     * with actual values from BookingDetails.json.
     */
    public static String replacePlaceholders(String value) throws IOException {
        JSONObject details = new JSONObject(Files.readString(
                Paths.get(FrameworkConfigReader.getFrameworkConfig("BookingDetails")), StandardCharsets.UTF_8));

        for (String key : details.keySet()) {
            value = value.replace("{" + key + "}", details.getString(key));
        }
        return value;
    }
}
