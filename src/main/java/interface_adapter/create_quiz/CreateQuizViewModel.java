package interface_adapter.create_quiz;

import java.util.ArrayList;

import interface_adapter.ViewModel;

/**
 * The view model for the Create Quiz view.
 */
public class CreateQuizViewModel extends ViewModel<CreateQuizState> {
    public static final String VIEW_NAME = "create quiz";

    /**
     * Creates the view model with an empty state.
     */
    public CreateQuizViewModel() {
        super(VIEW_NAME);
        setState(new CreateQuizState());
    }

    /**
     * Clears the screen for a new quiz (keeps the loaded categories) and tells the view.
     */
    public void startNewQuiz() {
        final CreateQuizState state = getState();
        state.setQuestionTexts(new ArrayList<>());
        state.setCanSave(false);
        state.setSaveSuccessful(false);
        state.setStatusMessage("Ready.");
        firePropertyChanged();
    }
}
