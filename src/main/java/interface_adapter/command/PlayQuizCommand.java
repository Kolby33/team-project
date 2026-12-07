package interface_adapter.command;

import java.util.function.Supplier;

import interface_adapter.play_quiz.PlayQuizController;

/** Starts the quiz that is selected when the command runs. */
public class PlayQuizCommand implements Command {
  private final PlayQuizController controller;
  private final Supplier<String> quizId;

  /**
   * Creates the command.
   *
   * @param controller the Play Quiz controller that does the work
   * @param quizId gives the id of the selected quiz
   */
  public PlayQuizCommand(PlayQuizController controller, Supplier<String> quizId) {
    this.controller = controller;
    this.quizId = quizId;
  }

  @Override
  public void execute() {
    controller.startQuiz(quizId.get());
  }
}
