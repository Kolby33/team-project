package data_access;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import entity.Question;
import use_case.create_quiz.CreateQuizInputData;
import use_case.create_quiz.FetchQuestionsDataAccessInterface;

/**
 * Gets questions and categories from the Open Trivia Database (https://opentdb.com).
 *
 * <p>Uses two endpoints: api_category.php for the category list, and api.php for
 * questions filtered by category, difficulty and amount. Answers are requested in
 * RFC 3986 URL encoding so special characters (quotes, accents) decode correctly,
 * and the JSON is parsed with Gson.</p>
 */
public class OpenTriviaGateway implements FetchQuestionsDataAccessInterface {
    private static final String BASE_URL = "https://opentdb.com/";
    private static final int TIMEOUT_MILLIS = 5000;

    /** The API allows one request every 5 seconds per IP address. */
    private static final long RATE_LIMIT_MILLIS = 5000;

    private static final int SUCCESS = 0;
    private static final int NO_RESULTS = 1;
    private static final int INVALID_PARAMETER = 2;
    private static final int RATE_LIMITED = 5;

    private final Random random;

    /** Category name to API id, filled the first time categories are fetched. */
    private final Map<String, Integer> categoryIds = new LinkedHashMap<>();
    private long lastRequestTime;

    /**
     * Creates a gateway that shuffles answer choices randomly.
     */
    public OpenTriviaGateway() {
        this(new Random());
    }

    /**
     * Creates a gateway with a given random generator (use a seeded one in tests).
     * @param random used to shuffle the answer choices
     */
    public OpenTriviaGateway(Random random) {
        this.random = random;
    }

    @Override
    public synchronized List<String> fetchCategories() {
        if (categoryIds.isEmpty()) {
            categoryIds.putAll(parseCategories(get(BASE_URL + "api_category.php")));
        }
        return new ArrayList<>(categoryIds.keySet());
    }

    @Override
    public synchronized List<Question> fetchQuestions(String category, String difficulty, int amount) {
        final StringBuilder url = new StringBuilder(BASE_URL + "api.php?type=multiple&encode=url3986");
        url.append("&amount=").append(amount);
        if (!isAny(category)) {
            final Integer categoryId = categoryIdFor(category);
            if (categoryId == null) {
                throw new IllegalArgumentException("Unknown category: " + category);
            }
            url.append("&category=").append(categoryId);
        }
        if (!isAny(difficulty)) {
            url.append("&difficulty=").append(difficulty);
        }
        return parseQuestions(get(url.toString()), random);
    }

    /**
     * Turns an api.php response into questions. The correct answer is shuffled in
     * among the incorrect ones, and correctIndex points to where it ended up.
     * @param json the response body, requested with encode=url3986
     * @param random used to shuffle the answer choices
     * @return the questions, with their real category and difficulty
     */
    static List<Question> parseQuestions(String json, Random random) {
        final JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        checkResponseCode(root.get("response_code").getAsInt());

        final List<Question> questions = new ArrayList<>();
        for (JsonElement element : root.getAsJsonArray("results")) {
            final JsonObject result = element.getAsJsonObject();
            final String correctAnswer = decode(result.get("correct_answer").getAsString());

            final List<String> choices = new ArrayList<>();
            choices.add(correctAnswer);
            for (JsonElement incorrect : result.getAsJsonArray("incorrect_answers")) {
                choices.add(decode(incorrect.getAsString()));
            }
            Collections.shuffle(choices, random);

            questions.add(new Question(
                    decode(result.get("question").getAsString()),
                    choices,
                    choices.indexOf(correctAnswer),
                    decode(result.get("category").getAsString()),
                    decode(result.get("difficulty").getAsString())));
        }
        return questions;
    }

    /**
     * Turns an api_category.php response into a map from category name to id.
     * @param json the response body
     * @return category names (in the API's order) mapped to their ids
     */
    static Map<String, Integer> parseCategories(String json) {
        final JsonArray categories = JsonParser.parseString(json).getAsJsonObject()
                .getAsJsonArray("trivia_categories");
        final Map<String, Integer> ids = new LinkedHashMap<>();
        for (JsonElement element : categories) {
            final JsonObject category = element.getAsJsonObject();
            ids.put(category.get("name").getAsString(), category.get("id").getAsInt());
        }
        return ids;
    }

    /**
     * Turns the API's response code into a clear error, or does nothing on success.
     * @param responseCode the response_code field of the API's answer
     */
    static void checkResponseCode(int responseCode) {
        switch (responseCode) {
            case SUCCESS:
                return;
            case NO_RESULTS:
                throw new IllegalStateException(
                        "Not enough questions for that category and difficulty. Try fewer questions.");
            case INVALID_PARAMETER:
                throw new IllegalArgumentException("The trivia API rejected the request.");
            case RATE_LIMITED:
                throw new IllegalStateException("Too many requests. Wait a few seconds and try again.");
            default:
                throw new IllegalStateException("The trivia API returned error code " + responseCode + ".");
        }
    }

    private Integer categoryIdFor(String category) {
        if (categoryIds.isEmpty()) {
            fetchCategories();
        }
        return categoryIds.get(category);
    }

    private static boolean isAny(String choice) {
        return choice == null || choice.isBlank() || CreateQuizInputData.ANY.equals(choice);
    }

    private static String decode(String urlEncoded) {
        return URLDecoder.decode(urlEncoded, StandardCharsets.UTF_8);
    }

    /**
     * Sends a GET request and returns the body, waiting first if the last request
     * was less than 5 seconds ago (the API's rate limit).
     */
    private String get(String url) {
        waitForRateLimit();
        try {
            final HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MILLIS);
            connection.setReadTimeout(TIMEOUT_MILLIS);
            try (InputStream body = connection.getInputStream()) {
                return new String(body.readAllBytes(), StandardCharsets.UTF_8);
            }
            finally {
                lastRequestTime = System.currentTimeMillis();
                connection.disconnect();
            }
        }
        catch (IOException e) {
            throw new UncheckedIOException("Couldn't reach the trivia API: " + e.getMessage(), e);
        }
    }

    private void waitForRateLimit() {
        final long wait = lastRequestTime + RATE_LIMIT_MILLIS - System.currentTimeMillis();
        if (wait > 0) {
            try {
                Thread.sleep(wait);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}