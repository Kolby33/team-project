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
        assertEquals("Success! Fetched 2 questions (General, easy). Enter a name and click Save.",
                state.getStatusMessage());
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

    @Test
    void duplicateNameErrorPreservesQuestions() {
        final List<Question> questions = List.of(
                new Question("Q1", List.of("A", "B"),
                        0, "General", "easy"));

        presenter.prepareSuccessView(questions);

        presenter.prepareFailView(
                "A quiz with this name already exists.");

        final CreateQuizState state = viewModel.getState();

        assertEquals(questions, state.getQuestions());
        assertTrue(state.canSave());
        assertFalse(state.isSaveSuccessful());

        assertEquals(
                "Error: A quiz with this name already exists.",
                state.getStatusMessage());
    }

    @Test
    void successfulSaveClearsQuestions() {
        presenter.prepareSuccessView(List.of(
                new Question("Q1", List.of("A", "B"),
                        0, "General", "easy")));

        presenter.prepareSaveSuccessView();

        final CreateQuizState state = viewModel.getState();

        assertTrue(state.getQuestions().isEmpty());
        assertTrue(state.getQuestionTexts().isEmpty());
        assertFalse(state.canSave());
        assertTrue(state.isSaveSuccessful());
    }

    @Test
    void mixedQuestionsDoNotClaimOneCategoryOrDifficulty() {
        presenter.prepareSuccessView(List.of(
                new Question("Q1", List.of("A", "B"), 0, "History", "easy"),
                new Question("Q2", List.of("C", "D"), 1, "Sports", "hard")));

        assertEquals("Success! Fetched 2 questions. Enter a name and click Save.",
                viewModel.getState().getStatusMessage());
    }

    @Test
    void categoriesStartWithAny() {
        presenter.prepareCategoriesView(List.of("General Knowledge", "History"));

        final CreateQuizState state = viewModel.getState();
        assertEquals(List.of("Any", "General Knowledge", "History"), state.getCategories());
        assertTrue(state.areCategoriesLoaded());
    }

    @Test
    void startNewQuizClearsTheScreenButKeepsCategories() {
        presenter.prepareCategoriesView(List.of("History"));
        presenter.prepareSuccessView(List.of(new Question("Q1", List.of("A", "B"), 0, "History", "easy")));
        presenter.prepareSaveSuccessView();

        viewModel.startNewQuiz();

        final CreateQuizState state = viewModel.getState();
        assertTrue(state.getQuestionTexts().isEmpty());
        assertFalse(state.canSave());
        assertFalse(state.isSaveSuccessful());
        assertEquals("Ready.", state.getStatusMessage());
        assertEquals(List.of("Any", "History"), state.getCategories());
    }
}
