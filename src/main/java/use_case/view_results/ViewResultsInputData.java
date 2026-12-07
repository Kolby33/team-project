package use_case.view_results;

/**
 * Input data for the View Results use case.
 */
public class ViewResultsInputData {
  private final String attemptId;

  /**
   * Creates the input data.
   * @param attemptId the id of the attempt to show
   */
  public ViewResultsInputData(String attemptId) {
    this.attemptId = attemptId;
  }

  public String getAttemptId() {
    return attemptId;
  }
}