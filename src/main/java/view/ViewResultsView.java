package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import interface_adapter.command.Command;
import interface_adapter.view_results.ViewResultsState;
import interface_adapter.view_results.ViewResultsViewModel;

/**
 * The screen showing the score and the question-by-question breakdown of an attempt.
 */
public class ViewResultsView extends JPanel implements PropertyChangeListener {
  private static final String[] COLUMNS = {"Question", "Your answer", "Correct answer", "Result"};

  private final String viewName = ViewResultsViewModel.VIEW_NAME;

  private final JLabel nameLabel = new JLabel();
  private final JLabel scoreLabel = new JLabel();
  private final JLabel errorLabel = new JLabel();
  private final JButton doneButton = new JButton("Done");
  private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
    @Override
    public boolean isCellEditable(int row, int column) {
      return false;
    }
  };

  /** What the Done button does. Set when the app is wired together. */
  private Command doneCommand = () -> { };

  /**
   * Creates the view.
   * @param viewResultsViewModel the view model this screen displays
   */
  public ViewResultsView(ViewResultsViewModel viewResultsViewModel) {
    viewResultsViewModel.addPropertyChangeListener(this);

    final JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    errorLabel.setForeground(Color.RED);
    header.add(nameLabel);
    header.add(scoreLabel);
    header.add(errorLabel);

    final JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    bottom.add(doneButton);
    doneButton.addActionListener(evt -> doneCommand.execute());

    setLayout(new BorderLayout());
    add(header, BorderLayout.NORTH);
    final JTable table = new JTable(tableModel);
    table.setDefaultRenderer(Object.class, new FullTextRenderer());
    add(new JScrollPane(table), BorderLayout.CENTER);
    add(bottom, BorderLayout.SOUTH);

    showState(viewResultsViewModel.getState());
  }

  public String getViewName() {
    return viewName;
  }

  /**
   * Sets the command the Done button runs.
   *
   * @param doneCommand the command to run
   */
  public void setDoneCommand(Command doneCommand) {
    this.doneCommand = doneCommand;
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    showState((ViewResultsState) evt.getNewValue());
  }

  private void showState(ViewResultsState state) {
    nameLabel.setText(state.getQuizName());
    scoreLabel.setText(state.getScoreText());
    errorLabel.setText(state.getErrorMessage());

    tableModel.setRowCount(0);
    for (String[] row : state.getRows()) {
      tableModel.addRow(row);
    }
  }

  /** Shows a cell's full text on hover, since long text is cut off in the column. */
  private static final class FullTextRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
      super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
      setToolTipText(getText());
      return this;
    }
  }
}