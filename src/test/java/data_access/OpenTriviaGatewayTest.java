package data_access;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;

import entity.Question;

/**
 * Tests the parsing of real-shaped Open Trivia DB responses, without using the network.
 */
class OpenTriviaGatewayTest {
    /** One question as api.php returns it with encode=url3986. */
    private static final String QUESTIONS_JSON = "{\"response_code\":0,\"results\":[{"
            + "\"type\":\"multiple\",\"difficulty\":\"medium\","
            + "\"category\":\"Science%3A%20Computers\","
            + "\"question\":\"What%20does%20%22CPU%22%20stand%20for%3F\","
            + "\"correct_answer\":\"Central%20Processing%20Unit\","
            + "\"incorrect_answers\":[\"Central%20Process%20Unit\",\"Computer%20Personal%20Unit\","
            + "\"Caf%C3%A9%20Processor%20Unit\"]}]}";

    private static final String CATEGORIES_JSON = "{\"trivia_categories\":["
            + "{\"id\":9,\"name\":\"General Knowledge\"},"
            + "{\"id\":18,\"name\":\"Science: Computers\"}]}";

    @Test
    void parsesAndDecodesAQuestion() {
        final List<Question> questions = OpenTriviaGateway.parseQuestions(QUESTIONS_JSON, new Random(1));

        assertEquals(1, questions.size());
        final Question question = questions.get(0);
        assertEquals("What does \"CPU\" stand for?", question.getText());
        assertEquals("Science: Computers", question.getCategory());
        assertEquals("medium", question.getDifficulty());
        assertEquals(4, question.getChoices().size());
        assertTrue(question.getChoices().contains("Café Processor Unit"));
    }

    @Test
    void correctIndexPointsToTheCorrectAnswerAfterShuffling() {
        for (int seed = 0; seed < 20; seed++) {
            final Question question = OpenTriviaGateway.parseQuestions(QUESTIONS_JSON, new Random(seed)).get(0);
            assertEquals("Central Processing Unit", question.getChoices().get(question.getCorrectIndex()));
        }
    }

    @Test
    void parsesCategoriesInOrderWithTheirIds() {
        final Map<String, Integer> categories = OpenTriviaGateway.parseCategories(CATEGORIES_JSON);

        assertEquals(List.of("General Knowledge", "Science: Computers"), List.copyOf(categories.keySet()));
        assertEquals(18, categories.get("Science: Computers").intValue());
    }

    @Test
    void responseCodesBecomeClearErrors() {
        assertDoesNotThrow(() -> OpenTriviaGateway.checkResponseCode(0));

        final Exception noResults = assertThrows(IllegalStateException.class,
                () -> OpenTriviaGateway.checkResponseCode(1));
        assertTrue(noResults.getMessage().startsWith("Not enough questions"));

        final Exception rateLimited = assertThrows(IllegalStateException.class,
                () -> OpenTriviaGateway.checkResponseCode(5));
        assertTrue(rateLimited.getMessage().startsWith("Too many requests"));
    }
}