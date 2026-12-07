package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.JTable;

import org.junit.jupiter.api.Test;

import interface_adapter.browse.BrowseState;
import interface_adapter.browse.BrowseViewModel;
import interface_adapter.view_results.ViewResultsViewModel;

class CommandButtonTest {

  @Test
  void browseButtonsRunTheirCommandsOnTheSelectedRow() {
    final BrowseViewModel viewModel = new BrowseViewModel();
    final BrowseView view = new BrowseView(viewModel);
    final List<String> ran = new ArrayList<>();
    view.setPlayCommand(() -> ran.add("play " + view.getSelectedQuizId()));
    view.setResultsCommand(() -> ran.add("results " + view.getSelectedAttemptId()));
    view.setCreateCommand(() -> ran.add("create"));
    // Rows are given out of order, so the table's sorting has to be undone correctly.
    viewModel.setState(new BrowseState(
        List.of(new BrowseState.Row("q-z", "Zebra", "1", "2026-01-01 10:00"),
            new BrowseState.Row("q-a", "Apple", "1", "2026-01-01 10:00")),
        List.of(new BrowseState.Row("a-old", "Old", "1/1", "2026-01-01 10:00"),
            new BrowseState.Row("a-new", "New", "1/1", "2026-02-01 10:00")),
        ""));
    viewModel.firePropertyChanged();
    final List<JTable> tables = find(view, JTable.class);
    tables.get(0).setRowSelectionInterval(0, 0);
    tables.get(1).setRowSelectionInterval(0, 0);

    click(view, "Play Selected Quiz");
    click(view, "View Results");
    click(view, "Create Quiz");

    assertEquals(List.of("play q-a", "results a-new", "create"), ran);
  }

  @Test
  void browseButtonsDoNothingWithoutASelection() {
    final BrowseView view = new BrowseView(new BrowseViewModel());
    final List<String> ran = new ArrayList<>();
    view.setPlayCommand(() -> ran.add("play"));
    view.setResultsCommand(() -> ran.add("results"));

    click(view, "Play Selected Quiz");
    click(view, "View Results");

    assertEquals(List.of(), ran);
  }

  @Test
  void doneButtonRunsItsCommand() {
    final ViewResultsView view = new ViewResultsView(new ViewResultsViewModel());
    final List<String> ran = new ArrayList<>();
    view.setDoneCommand(() -> ran.add("done"));

    click(view, "Done");

    assertEquals(List.of("done"), ran);
  }

  private static void click(Container view, String text) {
    find(view, AbstractButton.class).stream()
        .filter(button -> text.equals(button.getText()))
        .findFirst()
        .orElseThrow()
        .doClick(0);
  }

  private static <T> List<T> find(Container container, Class<T> type) {
    final List<T> found = new ArrayList<>();
    for (Component child : container.getComponents()) {
      if (type.isInstance(child)) {
        found.add(type.cast(child));
      }
      if (child instanceof Container) {
        found.addAll(find((Container) child, type));
      }
    }
    return found;
  }
}
