package interface_adapter.create_quiz;

import java.util.List;

import entity.Question;
import use_case.create_quiz.CreateQuizInputBoundary;
import use_case.create_quiz.CreateQuizInputData;

/**
 * Turns Create Quiz button clicks into calls to the use case.
 */
public class CreateQuizController {
    private final CreateQuizInputBoundary interactor;

    /**
     * Creates the controller.
     * @param interactor the Create Quiz use case
     */
    public CreateQuizController(CreateQuizInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Fetches questions with the user's choices.
     * @param category the category name, or "Any"
     * @param difficulty "easy", "medium" or "hard", or "Any"
     * @param amount how many questions to fetch
     */
    public void fetchQuestions(String category, String difficulty, int amount) {
        interactor.execute(new CreateQuizInputData(category, difficulty, amount));
    }

    /**
     * Loads the categories the user can choose from.
     */
    public void loadCategories() {
        interactor.loadCategories();
    }

    /**
     * Saves the fetched questions as a new quiz.
     * @param name the quiz name
     * @param questions the questions to save
     */
    public void saveQuiz(String name, List<Question> questions) {
        interactor.saveQuiz(name, questions);
    }
}
