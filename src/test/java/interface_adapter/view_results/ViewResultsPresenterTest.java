package interface_adapter.view_results;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import interface_adapter.ViewManagerModel;
import use_case.view_results.ViewResultsOutputData;

class ViewResultsPresenterTest {
  private ViewResultsViewModel viewModel;
  private ViewManagerModel viewManagerModel;
  private ViewResultsPresenter presenter;

  @BeforeEach
  void setUp() {
    viewModel = new ViewResultsViewModel();
    viewManagerModel = new ViewManagerModel();
    presenter = new ViewResultsPresenter(viewModel, viewManagerModel);
  }

  private static ViewResultsOutputData results() {
    return new ViewResultsOutputData("Warmup", 1, 2, List.of(
        new ViewResultsOutputData.Row("Capital of France?", "Paris", "Paris", true),
        new ViewResultsOutputData.Row("The Red Planet?", "Venus", "Mars", false)));
  }

  @Test
  void showsQuizNameAndScore() {
    presenter.prepareSuccessView(results());

    assertEquals("Warmup", viewModel.getState().getQuizName());
    assertEquals("Score: 1 / 2", viewModel.getState().getScoreText());
    assertEquals("", viewModel.getState().getErrorMessage());
  }

  @Test
  void marksRightAndWrongRows() {
    presenter.prepareSuccessView(results());

    final List<String[]> rows = viewModel.getState().getRows();
    assertEquals(2, rows.size());
    assertArrayEquals(new String[] {"Capital of France?", "Paris", "Paris", "✓"}, rows.get(0));
    assertArrayEquals(new String[] {"The Red Planet?", "Venus", "Mars", "✗"}, rows.get(1));
  }

  @Test
  void failureClearsEarlierResults() {
    presenter.prepareSuccessView(results());

    presenter.prepareFailView("Unable to load attempt results.");

    assertEquals("", viewModel.getState().getQuizName());
    assertEquals("", viewModel.getState().getScoreText());
    assertTrue(viewModel.getState().getRows().isEmpty());
    assertEquals("Unable to load attempt results.", viewModel.getState().getErrorMessage());
  }

  @Test
  void switchesToResultsScreenOnSuccessAndFailure() {
    final List<Object> shownViews = new ArrayList<>();
    viewManagerModel.addPropertyChangeListener(evt -> shownViews.add(evt.getNewValue()));

    presenter.prepareSuccessView(results());
    presenter.prepareFailView("Unable to load attempt results.");

    assertEquals(
        List.of(ViewResultsViewModel.VIEW_NAME, ViewResultsViewModel.VIEW_NAME), shownViews);
  }
}
