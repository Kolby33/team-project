package use_case.create_quiz;

import entity.Question;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import entity.Quiz;

import static org.mockito.Mockito.*;

/**
 * Tests for the CreateQuizInteractor.
 * We use fake gateways and presenters to test the business logic in isolation.
 */
class CreateQuizInteractorTest {

    @Test
    void successTest() {
        // 1. Arrange: Fake gateway that returns 2 questions successfully
        FetchQuestionsDataAccessInterface fakeGateway = new FetchQuestionsDataAccessInterface() {
            @Override
            public List<Question> fetchQuestions(String category, String difficulty, int amount) {
                return List.of(
                        new Question("Q1", List.of("A", "B"), 0, "General", "easy"),
                        new Question("Q2", List.of("C", "D"), 1, "General", "easy"));
            }

            @Override
            public List<String> fetchCategories() {
                return List.of();
            }
        };

        // Fake save gateway (does nothing, just prevents a NullPointerException)
        SaveQuizDataAccessInterface fakeSaveGateway =
                mock(SaveQuizDataAccessInterface.class);

        // Add a flag to track if the presenter was called
        boolean[] called = {false};

        // 2. Arrange: Fake presenter that tests if the success view is called
        CreateQuizOutputBoundary fakePresenter = new CreateQuizOutputBoundary() {
            @Override
            public void prepareSuccessView(List<Question> questions) {
                called[0] = true; // Set flag
                assertEquals(2, questions.size());
                assertEquals("Q1", questions.get(0).getText());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }

            // ADD THIS HERE
            @Override
            public void prepareSaveSuccessView() {
                fail("Save success is unexpected during question fetching.");
            }

            @Override
            public void prepareCategoriesView(List<String> categories) {
                fail("Categories are not loaded when fetching questions.");
            }
        };

        // 3. Act: Run the interactor
        CreateQuizInteractor interactor = new CreateQuizInteractor(fakeGateway, fakeSaveGateway, fakePresenter);
        interactor.execute(new CreateQuizInputData("General", "easy", 2));

        // Assert the flag was set
        assertTrue(called[0], "The presenter was never called!");
    }

    @Test
    void failureTest() {
        // 1. Arrange: Fake gateway that throws an error (simulating no internet)
        FetchQuestionsDataAccessInterface errorGateway = new FetchQuestionsDataAccessInterface() {
            @Override
            public List<Question> fetchQuestions(String category, String difficulty, int amount) {
                throw new RuntimeException("Network error");
            }

            @Override
            public List<String> fetchCategories() {
                throw new RuntimeException("Network error");
            }
        };

        SaveQuizDataAccessInterface fakeSaveGateway =
                mock(SaveQuizDataAccessInterface.class);
        boolean[] called = {false};

        // 2. Arrange: Fake presenter that expects the fail view
        CreateQuizOutputBoundary fakePresenter = new CreateQuizOutputBoundary() {
            @Override
            public void prepareSuccessView(List<Question> questions) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                called[0] = true; // Set flag
                assertTrue(error.contains("API Error"));
            }

            // ADD THIS HERE
            @Override
            public void prepareSaveSuccessView() {
                fail("Save success is unexpected during question fetching.");
            }

            @Override
            public void prepareCategoriesView(List<String> categories) {
                fail("Categories are not loaded when fetching questions.");
            }
        };

        // 3. Act: Run the interactor
        CreateQuizInteractor interactor = new CreateQuizInteractor(errorGateway, fakeSaveGateway, fakePresenter);
        interactor.execute(new CreateQuizInputData("General", "easy", 2));

        // Assert the flag was set
        assertTrue(called[0], "The fail presenter was never called!");
    }


    @Test
    void rejectsDuplicateQuizName() {
        SaveQuizDataAccessInterface saveGateway =
                mock(SaveQuizDataAccessInterface.class);

        CreateQuizOutputBoundary presenter =
                mock(CreateQuizOutputBoundary.class);

        when(saveGateway.quizNameExists("Science Quiz"))
                .thenReturn(true);

        CreateQuizInteractor interactor =
                new CreateQuizInteractor(
                        new data_access.FakeTriviaGateway(),
                        saveGateway,
                        presenter);

        List<Question> questions = List.of(
                new Question("Q1", List.of("A", "B"),
                        0, "General", "easy"));

        interactor.saveQuiz("Science Quiz", questions);

        verify(presenter).prepareFailView(
                "A quiz with this name already exists. "
                        + "Please choose another name.");

        verify(saveGateway, never()).saveQuiz(any(Quiz.class));
        verify(presenter, never()).prepareSaveSuccessView();
    }

    @Test
    void savesQuizWithUniqueName() {
        SaveQuizDataAccessInterface saveGateway =
                mock(SaveQuizDataAccessInterface.class);

        CreateQuizOutputBoundary presenter =
                mock(CreateQuizOutputBoundary.class);

        when(saveGateway.quizNameExists("New Quiz"))
                .thenReturn(false);

        CreateQuizInteractor interactor =
                new CreateQuizInteractor(
                        new data_access.FakeTriviaGateway(),
                        saveGateway,
                        presenter);

        List<Question> questions = List.of(
                new Question("Q1", List.of("A", "B"),
                        0, "General", "easy"));

        interactor.saveQuiz("New Quiz", questions);

        verify(saveGateway).saveQuiz(argThat(
                quiz -> quiz.getName().equals("New Quiz")
                        && quiz.getQuestions().equals(questions)));

        verify(presenter).prepareSaveSuccessView();
        verify(presenter, never()).prepareFailView(anyString());
    }

    @Test
    void handlesStorageFailure() {
        SaveQuizDataAccessInterface saveGateway =
                mock(SaveQuizDataAccessInterface.class);

        CreateQuizOutputBoundary presenter =
                mock(CreateQuizOutputBoundary.class);

        doThrow(new RuntimeException("Storage unavailable"))
                .when(saveGateway).saveQuiz(any(Quiz.class));

        CreateQuizInteractor interactor =
                new CreateQuizInteractor(
                        new data_access.FakeTriviaGateway(),
                        saveGateway,
                        presenter);

        List<Question> questions = List.of(
                new Question("Q1", List.of("A", "B"),
                        0, "General", "easy"));

        interactor.saveQuiz("New Quiz", questions);

        verify(presenter).prepareFailView(
                "Unable to save quiz. Please try again.");

        verify(presenter, never()).prepareSaveSuccessView();
    }

    @Test
    void rejectsBlankName() {
        SaveQuizDataAccessInterface saveGateway =
                mock(SaveQuizDataAccessInterface.class);

        CreateQuizOutputBoundary presenter =
                mock(CreateQuizOutputBoundary.class);

        CreateQuizInteractor interactor =
                new CreateQuizInteractor(
                        new data_access.FakeTriviaGateway(),
                        saveGateway,
                        presenter);

        interactor.saveQuiz("   ", List.of(
                new Question("Q1", List.of("A", "B"),
                        0, "General", "easy")));

        verify(presenter).prepareFailView(
                "Please enter a quiz name first.");

        verifyNoInteractions(saveGateway);
    }

    @Test
    void rejectsEmptyQuestions() {
        SaveQuizDataAccessInterface saveGateway =
                mock(SaveQuizDataAccessInterface.class);

        CreateQuizOutputBoundary presenter =
                mock(CreateQuizOutputBoundary.class);

        CreateQuizInteractor interactor =
                new CreateQuizInteractor(
                        new data_access.FakeTriviaGateway(),
                        saveGateway,
                        presenter);

        interactor.saveQuiz("Empty Quiz", List.of());

        verify(presenter).prepareFailView(
                "Please fetch questions before saving.");

        verifyNoInteractions(saveGateway);
    }

    // ----- Fetch options: category, difficulty, amount, and the category list -----

    /** A fake API that remembers what it was asked for. */
    private static class RecordingApi implements FetchQuestionsDataAccessInterface {
        private String category;
        private String difficulty;
        private int amount;

        @Override
        public List<Question> fetchQuestions(String category, String difficulty, int amount) {
            this.category = category;
            this.difficulty = difficulty;
            this.amount = amount;
            return List.of(new Question("Q1", List.of("A", "B"), 0, category, difficulty));
        }

        @Override
        public List<String> fetchCategories() {
            return List.of("General Knowledge", "Science: Computers");
        }
    }

    @Test
    void fetchPassesTheUsersChoicesToTheApi() {
        final RecordingApi api = new RecordingApi();
        final CreateQuizOutputBoundary presenter = mock(CreateQuizOutputBoundary.class);

        new CreateQuizInteractor(api, mock(SaveQuizDataAccessInterface.class), presenter)
                .execute(new CreateQuizInputData("Science: Computers", "medium", 7));

        assertEquals("Science: Computers", api.category);
        assertEquals("medium", api.difficulty);
        assertEquals(7, api.amount);
        verify(presenter, never()).prepareFailView(anyString());
    }

    @Test
    void amountOutsideOneToFiftyIsRejectedWithoutCallingTheApi() {
        final RecordingApi api = new RecordingApi();
        final CreateQuizOutputBoundary presenter = mock(CreateQuizOutputBoundary.class);
        final CreateQuizInteractor interactor =
                new CreateQuizInteractor(api, mock(SaveQuizDataAccessInterface.class), presenter);

        interactor.execute(new CreateQuizInputData(CreateQuizInputData.ANY, CreateQuizInputData.ANY, 0));
        interactor.execute(new CreateQuizInputData(CreateQuizInputData.ANY, CreateQuizInputData.ANY, 51));

        verify(presenter, times(2)).prepareFailView("Choose between 1 and 50 questions.");
        assertNull(api.category);
    }

    @Test
    void emptyResultShowsAnError() {
        final FetchQuestionsDataAccessInterface emptyApi = new RecordingApi() {
            @Override
            public List<Question> fetchQuestions(String category, String difficulty, int amount) {
                return List.of();
            }
        };
        final CreateQuizOutputBoundary presenter = mock(CreateQuizOutputBoundary.class);

        new CreateQuizInteractor(emptyApi, mock(SaveQuizDataAccessInterface.class), presenter)
                .execute(new CreateQuizInputData(CreateQuizInputData.ANY, CreateQuizInputData.ANY, 5));

        verify(presenter).prepareFailView("No questions returned.");
    }

    @Test
    void loadCategoriesShowsTheApisCategories() {
        final CreateQuizOutputBoundary presenter = mock(CreateQuizOutputBoundary.class);

        new CreateQuizInteractor(new RecordingApi(), mock(SaveQuizDataAccessInterface.class), presenter)
                .loadCategories();

        verify(presenter).prepareCategoriesView(List.of("General Knowledge", "Science: Computers"));
        verify(presenter, never()).prepareFailView(anyString());
    }

    @Test
    void categoryFailureStillLetsTheUserFetchFromAnyCategory() {
        final FetchQuestionsDataAccessInterface brokenApi = new RecordingApi() {
            @Override
            public List<String> fetchCategories() {
                throw new IllegalStateException("Network error");
            }
        };
        final CreateQuizOutputBoundary presenter = mock(CreateQuizOutputBoundary.class);

        new CreateQuizInteractor(brokenApi, mock(SaveQuizDataAccessInterface.class), presenter).loadCategories();

        verify(presenter).prepareCategoriesView(List.of());
        verify(presenter).prepareFailView(argThat(error -> error.startsWith("Couldn't load categories")));
    }
}
