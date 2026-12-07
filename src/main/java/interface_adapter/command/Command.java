package interface_adapter.command;

/**
 * An action wrapped in an object (the Command pattern). A button only knows this
 * interface, so what it does can change without editing the screen it is on.
 */
public interface Command {

  /** Performs the action. */
  void execute();
}
