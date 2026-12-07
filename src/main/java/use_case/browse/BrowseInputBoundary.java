package use_case.browse;

/** The actions available on the Browse screen. */
public interface BrowseInputBoundary {
    /** Reloads the saved quizzes and attempts. */
    void refresh();

    /**
     * Clears all saved quizzes.
     */
    void clearQuizzes();

    /**
     * Clears all previous attempts.
     */
    void clearHistory();
}