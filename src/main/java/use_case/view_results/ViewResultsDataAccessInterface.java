package use_case.view_results;

import entity.Attempt;

import java.util.Optional;

/**
 * The storage the View Results use case needs.
 */
public interface ViewResultsDataAccessInterface {

    /**
     * Finds a saved attempt.
     * @param attemptId the id of the attempt
     * @return the attempt, or empty if there is none with that id
     */
    Optional<Attempt> findById(String attemptId);
}