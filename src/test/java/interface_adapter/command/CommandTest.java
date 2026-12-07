package interface_adapter.command;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import interface_adapter.ViewManagerModel;
import interface_adapter.play_quiz.PlayQuizController;
import interface_adapter.view_results.ViewResultsController;
import use_case.play_quiz.AnswerQuestionInputData;
import use_case.play_quiz.PlayQuizInputBoundary;
import use_case.play_quiz.StartQuizInputData;

class CommandTest {

  @Test
  void viewResultsCommandShowsTheAttemptSelectedWhenItRuns() {
    final List<String> requested = new ArrayList<>();
    final String[] selected = {"first"};
    final Command command = new ViewResultsCommand(
        new ViewResultsController(data -> requested.add(data.getAttemptId())),
        () -> selected[0]);

    selected[0] = "second";
    command.execute();

    assertEquals(List.of("second"), requested);
  }

  @Test
  void playQuizCommandStartsTheSelectedQuiz() {
    final List<String> started = new ArrayList<>();
    final PlayQuizInputBoundary interactor = new PlayQuizInputBoundary() {
      @Override
      public void startQuiz(StartQuizInputData inputData) {
        started.add(inputData.getQuizId());
      }

      @Override
      public void answerQuestion(AnswerQuestionInputData inputData) {
        throw new AssertionError("not expected");
      }

      @Override
      public void quitQuiz() {
        throw new AssertionError("not expected");
      }
    };

    new PlayQuizCommand(new PlayQuizController(interactor), () -> "quiz-7").execute();

    assertEquals(List.of("quiz-7"), started);
  }

  @Test
  void showViewCommandSwitchesToItsScreen() {
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    final List<Object> shown = new ArrayList<>();
    viewManagerModel.addPropertyChangeListener(evt -> shown.add(evt.getNewValue()));

    new ShowViewCommand(viewManagerModel, "browse").execute();

    assertEquals(List.of("browse"), shown);
  }
}
