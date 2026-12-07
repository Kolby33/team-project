
package interface_adapter.create_quiz;

import java.util.ArrayList;
import java.util.List;

import entity.Question;
import use_case.create_quiz.CreateQuizOutputBoundary;

/**
 * Presenter for the Create Quiz use case: puts the results into the
 * CreateQuizViewModel, and the view updates itself when the state changes.
 */
public class CreateQuizPresenter implements CreateQuizOutputBoundary {
    private final CreateQuizViewModel createQuizViewModel;

    /**
     * Creates the presenter.
     * @param createQuizViewModel the view model of the Create Quiz screen
     */
    public CreateQuizPresenter(CreateQuizViewModel createQuizViewModel) {
        this.createQuizViewModel = createQuizViewModel;
    }

    @Override
    public void prepareSuccessView(List<Question> questions) {
        final List<String> questionTexts = new ArrayList<>();
        for (Question question : questions) {
            questionTexts.add(question.getText());
        }

        final CreateQuizState state = createQuizViewModel.getState();
        state.setQuestions(questions);
        state.setQuestionTexts(questionTexts);
        state.setCanSave(true);
        state.setSaveSuccessful(false);
        state.setStatusMessage("Success! Fetched " + questions.size()
                + " questions. Enter a name and click Save.");
        createQuizViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final CreateQuizState state = createQuizViewModel.getState();
        state.setSaveSuccessful(false);
        state.setStatusMessage("Error: " + error);
        createQuizViewModel.firePropertyChanged();
    }

    /**
     * Clears the creation form after a successful save
     * and displays a confirmation message.
     */
    @Override
    public void prepareSaveSuccessView() {
        final CreateQuizState state = createQuizViewModel.getState();
        state.setQuestions(new ArrayList<>());
        state.setQuestionTexts(new ArrayList<>());
        state.setCanSave(false);
        state.setSaveSuccessful(true);
        state.setStatusMessage(
                "Success! Quiz saved. Return to the library to play it!");
        createQuizViewModel.firePropertyChanged();
    }
}
