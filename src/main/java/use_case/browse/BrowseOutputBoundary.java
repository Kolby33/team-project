package use_case.browse;

/** Receives the results of the Browse use case. */
public interface BrowseOutputBoundary {

    /**
     * Shows the saved quizzes and attempts.
     *
     * @param outputData the lists to show
     */
    void prepareList(BrowseOutputData outputData);

    /**
     * Reports that the lists could not be loaded.
     *
     * @param errorMessage description of the failure
     */
    void prepareFailView(String errorMessage);

    /**
     * Reports a failed deletion without discarding
     * the currently displayed data.
     *
     * @param errorMessage description of the failure
     */
    void prepareClearFailView(String errorMessage);
}