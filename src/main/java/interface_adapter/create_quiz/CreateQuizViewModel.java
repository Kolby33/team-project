package interface_adapter.create_quiz;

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
}