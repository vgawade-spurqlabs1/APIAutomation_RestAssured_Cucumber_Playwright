import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Arrays;

public class ReportGenerator {

    private static final String API_URL = "https://api-newbridge.spurquality.com/api/public/framework-report/execute";
    private static final String CUCUMBER_FILE_PATH = "test-output/LB_API_CucumberResult.json";
    private static final String SPUR_FILE_PATH = "src/main/resources/SpurQualityConfig.json";
    private static final String EXECUTION_FILE_PATH = "src/main/resources/ExecutionConfig.json";
    private static final String HTML_REPORT_PATH = "test-output/api-custom-report.html";

    static class Result {
        int statusCode;
        String responseBody;
        String executionMessage;
    }

    public static Result generateReport() {
        Result result = new Result();
        String assemblyLocation = System.getProperty("user.dir");

        File cucumberFile = Paths.get(assemblyLocation, CUCUMBER_FILE_PATH).toFile();
        File spurFile = Paths.get(assemblyLocation, SPUR_FILE_PATH).toFile();
        File executionFile = Paths.get(assemblyLocation, EXECUTION_FILE_PATH).toFile();

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(API_URL);

            HttpEntity multipart = MultipartEntityBuilder.create()
                    .addBinaryBody("cucumberFile", cucumberFile)
                    .addBinaryBody("SpurQualityConfig", spurFile)
                    .addBinaryBody("executionConfig", executionFile)
                    .build();

            httpPost.setEntity(multipart);

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                result.statusCode = response.getStatusLine().getStatusCode();
                System.out.println("Status Code: " + result.statusCode);
                System.out.println("Response Headers: " + Arrays.toString(response.getAllHeaders()));
                result.responseBody = EntityUtils.toString(response.getEntity());
                System.out.println("Response Data: " + result.responseBody);
                result.executionMessage = response.getFirstHeader("x-execution-message") != null ?
                        response.getFirstHeader("x-execution-message").getValue() : null;
                System.out.println("Execution Message: " + result.executionMessage);
            }
        } catch (IOException e) {
            result.statusCode = -1;
            result.responseBody = "Error: " + e.getMessage();
            result.executionMessage = null;
            System.err.println("Error generating report: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    public static String getTimestamp() {
        return java.time.Instant.now().toString().replace(":", "-").replace(".", "-");
    }

    public static void savePdfToFile(byte[] data, String filePath, String message) {
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(filePath)) {
            fos.write(data);
            System.out.println("PDF saved to " + filePath + ". Message: " + message);
        } catch (IOException e) {
            System.err.println("Error saving PDF: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Result result = generateReport();
        int[] summary = parseSummaryFromHtml();
        String subject = "API Automation Test Execution Report - " + LocalDate.now();
        String body = buildEmailBody(result, summary);
        try {
            SendMail.sendEmail(subject, body, true);
            System.out.println("Email sent successfully.");
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static int[] parseSummaryFromHtml() {
        int total = 0, passed = 0, failed = 0;
        try {
            String html = Files.readString(Paths.get(HTML_REPORT_PATH));
            total = Integer.parseInt(extractValue(html, "Total Scenarios: "));
            passed = Integer.parseInt(extractValue(html, "Passed: "));
            failed = Integer.parseInt(extractValue(html, "Failed: "));
        } catch (Exception e) {
            System.err.println("Error parsing HTML report: " + e.getMessage());
            e.printStackTrace();
        }
        return new int[]{total, passed, failed};
    }

    private static String buildEmailBody(Result result, int[] summary) {
        StringBuilder body = new StringBuilder();
        body.append("Hi Team,<br><br>");
        body.append("The API automation tests have been executed successfully.<br><br>");
        body.append("<b>API Execution Summary:</b><br>");
        body.append("- Total Test Cases: ").append(summary[0]).append("<br>");
        body.append("- Passed Test Cases: ").append(summary[1]).append("<br>");
        body.append("- Failed Test Cases: ").append(summary[2]).append("<br><br>");
        if (result.statusCode == 200) {
            try {
                JSONObject json = new JSONObject(result.responseBody);
                String reportUrl = json.getString("reportUrl");
                body.append("Please find the detailed execution report at the link below:<br>")
                        .append("<a href=\"")
                        .append(reportUrl)
                        .append("\">Loanbook API Automation Report</a><br>");
            } catch (Exception e) {
                System.err.println("Failed to parse report URL: " + e.getMessage());
                e.printStackTrace();
                body.append("Report generated successfully, but failed to parse report URL.<br>");
            }
        } else {
            body.append("Failed to generate report.<br>");
        }
        body.append("<br>Best regards,<br>Automation Team");
        return body.toString();
    }

    private static String extractValue(String html, String label) {
        int start = html.indexOf(label) + label.length();
        int end = html.indexOf("</li>", start);
        return html.substring(start, end).trim();
    }
}
