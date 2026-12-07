package data_access;

import java.util.List;

import entity.Question;
import use_case.create_quiz.FetchQuestionsDataAccessInterface;

/**
 * A fake implementation of the gateway that returns hardcoded questions for testing,
 * so the app can be run and demoed without an internet connection.
 */
public class FakeTriviaGateway implements FetchQuestionsDataAccessInterface {

    /**
     * Returns a fixed list of questions without needing an internet connection.
     */
    @Override
    public List<Question> fetchQuestions(String category, String difficulty, int amount) {
        return List.of(
                new Question("Fake Q1: 2+2?", List.of("3", "4", "5"), 1, "Math", "easy"),
                new Question("Fake Q2: Capital of Canada?", List.of("Toronto", "Ottawa"), 1, "Geo", "easy")
        );
    }

    /**
     * Returns a fixed list of categories without needing an internet connection.
     */
    @Override
    public List<String> fetchCategories() {
        return List.of("Math", "Geo");
    }
}
