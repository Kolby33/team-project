package use_case.create_quiz;

import java.util.List;

import entity.Question;

/**
 * Where Create Quiz gets questions from (the trivia API, or a fake in tests).
 */
public interface FetchQuestionsDataAccessInterface {

    /**
     * Fetches multiple-choice questions.
     * Throws an unchecked exception if the request fails (no network, rate limit, not enough questions).
     * @param category the category name, or CreateQuizInputData.ANY for all categories
     * @param difficulty "easy", "medium" or "hard", or CreateQuizInputData.ANY
     * @param amount how many questions to fetch
     * @return the questions
     */
    List<Question> fetchQuestions(String category, String difficulty, int amount);

    /**
     * Fetches the names of the categories the user can choose from.
     * Throws an unchecked exception if the request fails.
     * @return the category names
     */
    List<String> fetchCategories();
}