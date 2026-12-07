package use_case.create_quiz;

import java.util.List;

import entity.Question;

/**
 * What the Create Quiz controller can ask the use case to do.
 */
public interface CreateQuizInputBoundary {

    /**
     * Fetches questions from the trivia API.
     * @param inputData the category, difficulty and number of questions
     */
    void execute(CreateQuizInputData inputData);

    /**
     * Loads the list of categories the user can choose from.
     */
    void loadCategories();

    /**
     * Saves the fetched questions as a new quiz.
     * @param name the quiz name
     * @param questions the questions to save
     */
    void saveQuiz(String name, List<Question> questions);
}