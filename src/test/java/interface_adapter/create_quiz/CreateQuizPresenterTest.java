package interface_adapter.create_quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.Question;

class CreateQuizPresenterTest {
    private CreateQuizViewModel viewModel;
    private CreateQuizPresenter presenter;
    private int changes;

    @BeforeEach
    void setUp() {
        viewModel = new CreateQuizViewModel();
        presenter = new CreateQuizPresenter(viewModel);
        changes = 0;
        viewModel.addPropertyChangeListener(evt -> changes++);
    }

    @Test
    void successPutsQuestionsInStateAndEnablesSave() {
        final List<Question> questions = List.of(
                new Question("Q1", List.of("A", "B"), 0, "General", "easy"),
                new Question("Q2", List.of("C", "D"), 1, "General", "easy"));

        presenter.prepareSuccessView(questions);

        final CreateQuizState state = viewModel.getState();
        assertEquals(questions, state.getQuestions());
        assertEquals(List.of("Q1", "Q2"), state.getQuestionTexts());
        assertTrue(state.canSave());
        assertEquals("Success! Fetched 2 questions. Enter a name and click Save.", state.getStatusMessage());
        assertEquals(1, changes);
    }

    @Test
    void failShowsErrorAndDoesNotEnableSave() {
        presenter.prepareFailView("API Error: timeout");

        final CreateQuizState state = viewModel.getState();
        assertEquals("Error: API Error: timeout", state.getStatusMessage());
        assertFalse(state.canSave());
        assertEquals(1, changes);
    }
}

