package interface_adapter.command;

import interface_adapter.ViewManagerModel;

/** Switches the app to another screen. */
public class ShowViewCommand implements Command {
  private final ViewManagerModel viewManagerModel;
  private final String viewName;

  /**
   * Creates the command.
   *
   * @param viewManagerModel controls which screen is visible
   * @param viewName the name of the screen to show
   */
  public ShowViewCommand(ViewManagerModel viewManagerModel, String viewName) {
    this.viewManagerModel = viewManagerModel;
    this.viewName = viewName;
  }

  @Override
  public void execute() {
    viewManagerModel.setState(viewName);
    viewManagerModel.firePropertyChanged();
  }
}
