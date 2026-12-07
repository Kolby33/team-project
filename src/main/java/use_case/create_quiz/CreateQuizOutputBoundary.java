package use_case.create_quiz;

import java.util.List;

import entity.Question;

/**
 * What the Create Quiz use case reports back to the presenter.
 */
public interface CreateQuizOutputBoundary {

    /**
     * Shows the fetched questions.
     * @param questions the questions returned by the API
     */
    void prepareSuccessView(List<Question> questions);

    /**
     * Shows an error message.
     * @param error what went wrong
     */
    void prepareFailView(String error);

    /**
     * Reports that a quiz has been successfully saved.
     */
    void prepareSaveSuccessView();

    /**
     * Shows the categories the user can choose from.
     * @param categories the category names (may be empty if they couldn't be loaded)
     */
    void prepareCategoriesView(List<String> categories);
}