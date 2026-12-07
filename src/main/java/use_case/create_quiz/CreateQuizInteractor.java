package use_case.create_quiz;

import java.util.List;

import entity.Question;
import entity.Quiz;

/**
 * The Create Quiz interactor: fetches questions from the trivia API with the
 * user's choices, and saves them as a new quiz with a unique name.
 */
public class CreateQuizInteractor implements CreateQuizInputBoundary {
    /** The API returns at most 50 questions per request. */
    public static final int MAX_QUESTIONS = 50;

    private final FetchQuestionsDataAccessInterface dataAccess;
    private final SaveQuizDataAccessInterface saveDataAccess;
    private final CreateQuizOutputBoundary presenter;

    /**
     * Creates the interactor.
     * @param dataAccess where questions and categories are fetched from
     * @param saveDataAccess where new quizzes are saved
     * @param presenter where results are sent to be shown
     */
    public CreateQuizInteractor(FetchQuestionsDataAccessInterface dataAccess,
                                SaveQuizDataAccessInterface saveDataAccess,
                                CreateQuizOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.saveDataAccess = saveDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(CreateQuizInputData inputData) {
        final int amount = inputData.getAmount();
        if (amount < 1 || amount > MAX_QUESTIONS) {
            presenter.prepareFailView("Choose between 1 and " + MAX_QUESTIONS + " questions.");
            return;
        }

        try {
            final List<Question> questions = dataAccess.fetchQuestions(
                    inputData.getCategory(), inputData.getDifficulty(), amount);
            if (questions.isEmpty()) {
                presenter.prepareFailView("No questions returned.");
            }
            else {
                presenter.prepareSuccessView(questions);
            }
        }
        catch (RuntimeException e) {
            presenter.prepareFailView("API Error: " + e.getMessage());
        }
    }

    @Override
    public void loadCategories() {
        try {
            presenter.prepareCategoriesView(dataAccess.fetchCategories());
        }
        catch (RuntimeException e) {
            // Still usable: the user can fetch from any category.
            presenter.prepareCategoriesView(List.of());
            presenter.prepareFailView("Couldn't load categories (" + e.getMessage()
                    + "). You can still fetch from any category.");
        }
    }

    /**
     * Validates and saves a quiz.
     * Quiz names must be unique.
     *
     * @param name the name of the quiz
     * @param questions the questions included in the quiz
     */
    @Override
    public void saveQuiz(String name, List<Question> questions) {

        if (name == null || name.isBlank()) {
            presenter.prepareFailView(
                    "Please enter a quiz name first.");
            return;
        }

        if (questions == null || questions.isEmpty()) {
            presenter.prepareFailView(
                    "Please fetch questions before saving.");
            return;
        }

        String quizName = name.trim();

        try {
            // Prevent duplicate quiz names.
            if (saveDataAccess.quizNameExists(quizName)) {
                presenter.prepareFailView(
                        "A quiz with this name already exists. "
                                + "Please choose another name.");
                return;
            }

            // Build the entity here.
            String id = "quiz-" + System.currentTimeMillis();
            Quiz newQuiz = new Quiz(
                    id, quizName, questions,
                    System.currentTimeMillis());

            // Save the quiz.
            saveDataAccess.saveQuiz(newQuiz);

        }
        catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to save quiz. Please try again.");
            return;
        }

        presenter.prepareSaveSuccessView();
    }
}
