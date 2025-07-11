package org.Spurqlabs.Utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.json.JSONObject;

public class JsonFileReader {

    public static Map<String, String> getHeadersFromJson(String filePath) throws IOException {
        String jsonContent = new String(Files.readAllBytes(Paths.get(filePath)));
        return new Gson().fromJson(jsonContent, new TypeToken<Map<String, String>>() {}.getType());
    }

    public static String getJsonAsString(String filePath) throws IOException {
        return new String(Files.readAllBytes(Paths.get(filePath)));
    }

    public static Map<String, String> getQueryParamsFromJson(String filePath) throws IOException {
        String jsonContent = new String(Files.readAllBytes(Paths.get(filePath)));
        return new Gson().fromJson(jsonContent, new TypeToken<Map<String, String>>() {}.getType());
    }
    public static void updateJsonFile(String filePath, JSONObject jsonObject) throws IOException {
        Files.write(Paths.get(filePath), jsonObject.toString(4).getBytes());
    }
}
