package interface_adapter.command;

import java.util.function.Supplier;

import interface_adapter.view_results.ViewResultsController;

/** Shows the results of the attempt that is selected when the command runs. */
public class ViewResultsCommand implements Command {
  private final ViewResultsController controller;
  private final Supplier<String> attemptId;

  /**
   * Creates the command.
   *
   * @param controller the View Results controller that does the work
   * @param attemptId gives the id of the selected attempt
   */
  public ViewResultsCommand(ViewResultsController controller, Supplier<String> attemptId) {
    this.controller = controller;
    this.attemptId = attemptId;
  }

  @Override
  public void execute() {
    controller.execute(attemptId.get());
  }
}
