package dev.px.leapfrog.Util.Thread;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;

public class NetworkUtil {

    public static final String API_2B2T_URL = "https://api.2b2t.vc";
    public static final String API_2B2T_ENDPOINT_QUEUE = "/queue";
    public static final String API_2B2T_ENDPOINT_PRIORITY_QUEUE = "/players/priority";
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();


    /**
     * Fetches response from given URL
     * @param requestUrl The complete URL for the API request
     * @return The response body as String, or null if request failed
     */
    @Nullable
    private static String fetchResponse(String requestUrl) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(requestUrl))
                    .header("Accept", "*/*")
                    .GET()
                    .timeout(Duration.ofSeconds(15))
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return response.body();
            } else {
                Leapfrog.LOGGER.warn("Received unexpected status code from API: " + response.statusCode());
                return null;
            }
        } catch (Exception e) {
            Leapfrog.LOGGER.error("Error fetching response from " + requestUrl, e);
            return null;
        }
    }

    /**
     * Asynchronously fetches response from given URL
     * @param requestUrl The complete URL for the API request
     * @return CompletableFuture containing the response body as String
     */
    public static CompletableFuture<String> fetchResponseAsync(String requestUrl) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(requestUrl))
                    .header("Accept", "*/*")
                    .GET()
                    .timeout(Duration.ofSeconds(15))
                    .build();

            return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        if (response.statusCode() == 200) {
                            return response.body();
                        }
                        Leapfrog.LOGGER.warn("Received unexpected status code from API: " + response.statusCode());
                        return null;
                    })
                    .exceptionally(e -> {
                        Leapfrog.LOGGER.error("Error fetching response from " + requestUrl, e);
                        return null;
                    });
        } catch (Exception e) {
            Leapfrog.LOGGER.error("Error creating request for " + requestUrl, e);
            return CompletableFuture.completedFuture(null);
        }
    }

    /**
     * Safely extracts an integer value from a JSON object
     * @param json The JSON object to extract from
     * @param key The key to look for
     * @param defaultValue Value to return if key doesn't exist or isn't valid
     * @return The extracted integer or defaultValue if extraction fails
     */
    private static int safeGetInt(JsonObject json, String key, int defaultValue) {
        if (json == null) return defaultValue;

        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) return defaultValue;

        try {
            return element.getAsInt();
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Safely parses JSON from a string
     * @param jsonStr The JSON string to parse
     * @return The parsed JsonObject or null if parsing fails
     */
    @Nullable
    private static JsonObject safeParseJson(String jsonStr) {
        if (jsonStr == null || jsonStr.isEmpty()) return null;

        try {
            JsonElement element = JsonParser.parseString(jsonStr);
            if (element.isJsonObject()) {
                return element.getAsJsonObject();
            }
        } catch (JsonSyntaxException e) {
            Leapfrog.LOGGER.error("Failed to parse JSON response", e);
        }
        return null;
    }

    /**
     * Retrieves the current 2b2t regular queue length from the API
     * @return The number of players in the regular queue, or -1 if an error occurs
     */
    public static int getQueue() {
        String response = fetchResponse(API_2B2T_URL + API_2B2T_ENDPOINT_QUEUE);
        JsonObject json = safeParseJson(response);
        return safeGetInt(json, "regular", -1);
    }

    /**
     * Retrieves the current 2b2t priority queue length from the API
     * @return The number of players in the priority queue, or -1 if an error occurs
     */
    public static int getPriorityQueue() {
        String response = fetchResponse(API_2B2T_URL + API_2B2T_ENDPOINT_PRIORITY_QUEUE);
        JsonObject json = safeParseJson(response);
        return safeGetInt(json, "count", -1);
    }

    /**
     * Asynchronously retrieves both regular and priority queue information
     * @return CompletableFuture containing an array with [regularQueue, priorityQueue]
     */
    public static CompletableFuture<int[]> getQueueInfoAsync() {
        CompletableFuture<String> regularFuture = fetchResponseAsync(API_2B2T_URL + API_2B2T_ENDPOINT_QUEUE);
        CompletableFuture<String> priorityFuture = fetchResponseAsync(API_2B2T_URL + API_2B2T_ENDPOINT_PRIORITY_QUEUE);

        return CompletableFuture.allOf(regularFuture, priorityFuture)
                .thenApply(v -> {
                    int regularQueue = -1;
                    int priorityQueue = -1;

                    try {
                        String regularResponse = regularFuture.get();
                        JsonObject regularJson = safeParseJson(regularResponse);
                        regularQueue = safeGetInt(regularJson, "regular", -1);

                        String priorityResponse = priorityFuture.get();
                        JsonObject priorityJson = safeParseJson(priorityResponse);
                        priorityQueue = safeGetInt(priorityJson, "count", -1);
                    } catch (Exception e) {
                        Leapfrog.LOGGER.error("Error processing queue information", e);
                    }

                    return new int[]{regularQueue, priorityQueue};
                });
    }
}
