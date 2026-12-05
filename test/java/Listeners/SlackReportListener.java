
package Listeners;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.testng.IConfigurationListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class SlackReportListener implements
        ITestListener,
        IConfigurationListener,
        ISuiteListener {

    // =====================================
    // 1. RESULT COUNTERS
    // =====================================

    private final AtomicInteger passed = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();
    private final AtomicInteger skipped = new AtomicInteger();
    private final AtomicInteger configErrors = new AtomicInteger();

    private final ConcurrentLinkedQueue<TestInfo> testResults =
            new ConcurrentLinkedQueue<>();

    private long startTime;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private record TestInfo(
            String name,
            String status,
            long duration,
            String error
    ) {}

    // =====================================
    // 2. SUITE START
    // =====================================

    @Override
    public void onStart(ISuite suite) {

        startTime = System.currentTimeMillis();

        passed.set(0);
        failed.set(0);
        skipped.set(0);
        configErrors.set(0);

        testResults.clear();

        System.out.println("===== SLACK SUITE STARTED =====");
    }

    // =====================================
    // 3. TEST RESULTS
    // =====================================

    @Override
    public void onTestSuccess(ITestResult result) {

        passed.incrementAndGet();
        addResult(result, "PASS");

        System.out.println(
                "SLACK PASSED: " + result.getName()
        );
    }

    @Override
    public void onTestFailure(ITestResult result) {

        failed.incrementAndGet();
        addResult(result, "FAIL");

        System.out.println(
                "SLACK FAILED: " + result.getName()
        );
    }

    @Override
    public void onTestSkipped(ITestResult result) {

        skipped.incrementAndGet();
        addResult(result, "SKIP");

        System.out.println(
                "SLACK SKIPPED: " + result.getName()
        );
    }

    @Override
    public void onConfigurationFailure(ITestResult result) {

        configErrors.incrementAndGet();
        addResult(result, "CONFIG ERROR");

        System.out.println(
                "SLACK CONFIG ERROR: " + result.getName()
        );
    }

    // =====================================
    // 4. SAVE TEST INFORMATION
    // =====================================

    private void addResult(ITestResult result, String status) {

        String name = result.getMethod().getDescription();

        if (name == null || name.isBlank()) {
            name = result.getMethod().getMethodName();
        }

        String error = "";

        if (result.getThrowable() != null) {

            Throwable throwable = result.getThrowable();

            error = throwable.getClass().getSimpleName();

            if (throwable.getMessage() != null) {
                error += ": " + throwable.getMessage();
            }
        }

        long duration = Math.max(
                0,
                result.getEndMillis() - result.getStartMillis()
        );

        testResults.add(
                new TestInfo(name, status, duration, error)
        );
    }

    // =====================================
    // 5. SLACK BLOCK HELPERS
    // =====================================

    private JsonObject header(String title) {

        JsonObject block = new JsonObject();
        block.addProperty("type", "header");

        JsonObject text = new JsonObject();
        text.addProperty("type", "plain_text");
        text.addProperty("text", title);

        block.add("text", text);
        return block;
    }

    private JsonObject section(String content) {

        JsonObject block = new JsonObject();
        block.addProperty("type", "section");

        JsonObject text = new JsonObject();
        text.addProperty("type", "mrkdwn");
        text.addProperty("text", content);

        block.add("text", text);
        return block;
    }

    private JsonObject divider() {

        JsonObject block = new JsonObject();
        block.addProperty("type", "divider");
        return block;
    }

    private JsonObject reportButton(String url) {

        JsonObject button = new JsonObject();
        button.addProperty("type", "button");
        button.addProperty("action_id", "view_allure_report");
        button.addProperty("url", url);
        button.addProperty("style", "primary");

        JsonObject text = new JsonObject();
        text.addProperty("type", "plain_text");
        text.addProperty("text", "View Full Allure Report");

        button.add("text", text);

        JsonArray elements = new JsonArray();
        elements.add(button);

        JsonObject actions = new JsonObject();
        actions.addProperty("type", "actions");
        actions.add("elements", elements);

        return actions;
    }

    // =====================================
    // 6. TEXT HELPERS
    // =====================================

    private String safe(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private String shorten(String value, int maxLength) {

        if (value == null) {
            return "";
        }

        if (value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength - 3) + "...";
    }

    // =====================================
    // 7. SEND MESSAGE TO SLACK
    // =====================================

    private void sendSlackMessage(
            String webhook,
            JsonObject payload) {

        for (int attempt = 1; attempt <= 3; attempt++) {

            try {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(webhook))
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofSeconds(20))
                        .POST(HttpRequest.BodyPublishers.ofString(
                                payload.toString(),
                                StandardCharsets.UTF_8
                        ))
                        .build();

                System.out.println(
                        "Sending Slack Report - Attempt " + attempt
                );

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                System.out.println(
                        "Slack HTTP Status: " + response.statusCode()
                );

                System.out.println(
                        "Slack Response: " + response.body()
                );

                if (response.statusCode() == 200) {

                    System.out.println(
                            "Slack report sent successfully!"
                    );
                    return;
                }

                if (response.statusCode() != 429) {
                    System.err.println("Slack report failed!");
                    return;
                }

                // Retry only when Slack returns HTTP 429
                if (attempt == 3) {
                    System.err.println(
                            "Slack rate limit: retry attempts exhausted."
                    );
                    return;
                }

                long waitSeconds = response.headers()
                        .firstValue("Retry-After")
                        .map(value -> {
                            try {
                                return Long.parseLong(value);
                            } catch (NumberFormatException e) {
                                return 2L;
                            }
                        })
                        .orElse(2L);

                Thread.sleep(
                        TimeUnit.SECONDS.toMillis(
                                Math.max(1, waitSeconds)
                        )
                );

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                System.err.println("Slack request interrupted.");
                return;

            } catch (Exception e) {

                System.err.println(
                        "Error sending Slack Report: " + e.getMessage()
                );
                return;
            }
        }
    }

    // =====================================
    // 8. SUITE FINISH
    // =====================================

    @Override
    public void onFinish(ISuite suite) {

        System.out.println("===== SLACK SUITE FINISHED =====");

        String webhook = System.getenv("SLACK_WEBHOOK_URL");

        if (webhook == null || webhook.isBlank()) {

            System.err.println(
                    "SLACK_WEBHOOK_URL is not configured!"
            );
            return;
        }

        System.out.println("Webhook configured: true");

        // =================================
        // 9. CALCULATE SUMMARY
        // =================================

        int total =
                passed.get() + failed.get() + skipped.get();

        boolean allPassed =
                total > 0
                        && failed.get() == 0
                        && skipped.get() == 0
                        && configErrors.get() == 0;

        double passRate = total == 0
                ? 0
                : passed.get() * 100.0 / total;

        long duration = Math.max(
                0,
                System.currentTimeMillis() - startTime
        );

        String status = allPassed
                ? ":white_check_mark: ALL PASSED"
                : ":warning: ATTENTION REQUIRED";

        String executionTime = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy HH:mm:ss"
                )
        );

        // =================================
        // 10. PROGRESS BAR
        // =================================

        int barLength = 10;

        int passedBars = total == 0
                ? 0
                : (int) Math.round(
                passed.get() * barLength * 1.0 / total
        );

        int failedBars = total == 0
                ? 0
                : (int) Math.round(
                failed.get() * barLength * 1.0 / total
        );

        // Keep progress bar at exactly 10 squares
        failedBars = Math.min(
                failedBars,
                barLength - passedBars
        );

        int remainingBars =
                barLength - passedBars - failedBars;

        String progressBar =
                ":large_green_square:".repeat(passedBars)
                        + ":red_square:".repeat(failedBars)
                        + ":white_large_square:".repeat(remainingBars);

        // =================================
        // 11. SORT TEST RESULTS
        // =================================

        List<TestInfo> sorted =
                new ArrayList<>(testResults);

        sorted.sort(
                Comparator.comparingInt((TestInfo t) -> {

                    return switch (t.status()) {

                        case "FAIL", "CONFIG ERROR" -> 0;
                        case "SKIP" -> 1;
                        default -> 2;
                    };

                }).thenComparing(TestInfo::name)
        );

        // =================================
        // 12. SPLIT RESULTS INTO BATCHES
        // =================================

        int batchSize = 12;

        int batchCount = Math.max(
                1,
                (sorted.size() + batchSize - 1) / batchSize
        );

        for (int batch = 0; batch < batchCount; batch++) {

            JsonArray blocks = new JsonArray();

            // Dashboard appears in first message
            if (batch == 0) {

                blocks.add(header(
                        "Demo 2 | Automation Dashboard"
                ));

                blocks.add(section(
                        "*Project:* V Learning - Cybersoft\n"
                                + "*Framework:* Java + Selenium + TestNG\n"
                                + "*Suite:* " + safe(suite.getName()) + "\n"
                                + "*Execution Time:* "
                                + executionTime + "\n"
                                + "*Status:* " + status
                ));

                blocks.add(divider());

                blocks.add(section(
                        "*:bar_chart: EXECUTION SUMMARY*\n\n"
                                + ":clipboard: *Total:* " + total
                                + "    :white_check_mark: *Passed:* "
                                + passed.get()
                                + "\n:x: *Failed:* " + failed.get()
                                + "    :fast_forward: *Skipped:* "
                                + skipped.get()
                                + "\n:warning: *Configuration Errors:* "
                                + configErrors.get()
                                + "\n:stopwatch: *Duration:* "
                                + String.format(
                                Locale.US,
                                "%.1f",
                                duration / 1000.0
                        )
                                + " seconds"
                ));

                blocks.add(section(
                        "*:chart_with_upwards_trend: PASS RATE*\n"
                                + progressBar
                                + "\n*"
                                + String.format(
                                Locale.US,
                                "%.1f%%",
                                passRate
                        )
                                + " Passed*"
                ));

                // Allure online report button
                String reportUrl =
                        System.getenv("ALLURE_REPORT_URL");

                if (reportUrl != null
                        && reportUrl.startsWith("https://")) {

                    blocks.add(reportButton(reportUrl));
                }

                blocks.add(divider());
            }

            // =================================
            // 13. TEST CASE RESULTS
            // =================================

            blocks.add(header(
                    batch == 0
                            ? "Test Case Results"
                            : "Test Case Results - Continued"
            ));

            int start = batch * batchSize;

            int end = Math.min(
                    start + batchSize,
                    sorted.size()
            );

            if (sorted.isEmpty()) {

                blocks.add(section(
                        "_No test case results recorded._"
                ));

            } else {

                blocks.add(section(
                        "*Showing " + (start + 1)
                                + " - " + end
                                + " of " + sorted.size() + " results*"
                ));
            }

            for (int i = start; i < end; i++) {

                TestInfo test = sorted.get(i);

                String emoji = switch (test.status()) {

                    case "PASS" -> ":white_check_mark:";
                    case "FAIL" -> ":x:";
                    case "SKIP" -> ":fast_forward:";
                    default -> ":warning:";
                };

                String testText =
                        emoji + " *"
                                + safe(shorten(test.name(), 150))
                                + "*"
                                + "\n*Status:* "
                                + test.status()
                                + " | *Duration:* "
                                + test.duration() + " ms";

                if (!test.error().isBlank()) {

                    testText += "\n*Error:* "
                            + safe(
                            shorten(test.error(), 250)
                    );
                }

                blocks.add(section(testText));
            }

            // =================================
            // 14. FOOTER
            // =================================

            if (batch == 0) {

                blocks.add(divider());

                blocks.add(section(
                        ":paperclip: *Evidence & Screenshots*\n"
                                + "Available in Allure Report."
                ));
            }

            // =================================
            // 15. BUILD PAYLOAD
            // =================================

            JsonObject payload = new JsonObject();

            payload.addProperty(
                    "text",
                    "Demo 2 Automation Report - "
                            + (allPassed
                            ? "ALL PASSED"
                            : "ATTENTION REQUIRED")
            );

            payload.add("blocks", blocks);

            // Avoid sending extra messages too quickly
            if (batch > 0) {

                try {

                    Thread.sleep(1200);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();
                    return;
                }
            }

            sendSlackMessage(webhook, payload);
        }

        System.out.println(
                "===== SLACK DASHBOARD COMPLETED ====="
        );
    }
}
