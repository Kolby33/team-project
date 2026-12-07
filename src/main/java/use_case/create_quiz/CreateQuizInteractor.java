package use_case.create_quiz;

import entity.Question;
import entity.Quiz;
import java.util.List;

public class CreateQuizInteractor implements CreateQuizInputBoundary {
    private final FetchQuestionsDataAccessInterface dataAccess;
    private final SaveQuizDataAccessInterface saveDataAccess; // NEW
    private final CreateQuizOutputBoundary presenter;

    // Update constructor to take the save gateway
    public CreateQuizInteractor(FetchQuestionsDataAccessInterface dataAccess,
                                SaveQuizDataAccessInterface saveDataAccess,
                                CreateQuizOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.saveDataAccess = saveDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(String category, int amount) {
        try {
            List<Question> questions = dataAccess.fetchQuestions(category, amount);
            if (questions.isEmpty()) {
                presenter.prepareFailView("No questions returned.");
            } else {
                presenter.prepareSuccessView(questions);
            }
        } catch (Exception e) {
            presenter.prepareFailView("API Error: " + e.getMessage());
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

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to save quiz. Please try again.");
            return;
        }

        presenter.prepareSaveSuccessView();
    }

}