package interface_adapter.browse;

import use_case.browse.BrowseInputBoundary;

/** Passes Browse screen actions to the interactor. */
public class BrowseController {

    private final BrowseInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the Browse use case
     */
    public BrowseController(
            BrowseInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Forwards the request to reload the lists. */
    public void refresh() {
        interactor.refresh();
    }

    /**
     * Forwards the request to clear saved quizzes.
     */
    public void clearQuizzes() {
        interactor.clearQuizzes();
    }

    /**
     * Forwards the request to clear attempt history.
     */
    public void clearHistory() {
        interactor.clearHistory();
    }
}