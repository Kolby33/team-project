package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JTable;

import org.junit.jupiter.api.Test;

import interface_adapter.view_results.ViewResultsViewModel;

class ViewResultsViewTest {

  @Test
  void hoveringACellShowsItsFullText() {
    final ViewResultsViewModel viewModel = new ViewResultsViewModel();
    final ViewResultsView view = new ViewResultsView(viewModel);
    final String question = "A very long question that does not fit inside its column?";
    viewModel.getState().setRows(
        new ArrayList<>(List.of(new String[][] {{question, "Venus", "Mars", "✗"}})));
    viewModel.firePropertyChanged();

    final JTable table = findTable(view);
    final Component cell = table.prepareRenderer(table.getCellRenderer(0, 0), 0, 0);

    assertEquals(question, ((JComponent) cell).getToolTipText());
  }

  private static JTable findTable(Container container) {
    for (Component child : container.getComponents()) {
      if (child instanceof JTable) {
        return (JTable) child;
      }
      if (child instanceof Container) {
        final JTable table = findTable((Container) child);
        if (table != null) {
          return table;
        }
      }
    }
    return null;
  }
}
