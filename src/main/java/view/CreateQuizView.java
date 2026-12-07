package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.Timer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import interface_adapter.create_quiz.CreateQuizController;
import interface_adapter.create_quiz.CreateQuizState;
import interface_adapter.create_quiz.CreateQuizViewModel;

/**
 * The screen where a quiz is created from questions fetched from the trivia API.
 * It only displays the CreateQuizState and forwards button clicks to the controller.
 */
public class CreateQuizView extends JPanel implements PropertyChangeListener {
    private final CreateQuizViewModel viewModel;

    private final JTextField nameField;
    private final JButton fetchButton;
    private final JButton saveButton;
    private final JButton goToPlayButton;
    private final DefaultListModel<String> listModel;
    private final JList<String> questionList;
    private final JTextArea statusArea;
    private final JScrollPane statusScroll;

    private CreateQuizController controller;

    /** What the navigation button does. Set when the app is wired together. */
    private Runnable navigateToPlay;

    /**
     * Creates the Create Quiz screen and starts listening to its view model.
     * @param viewModel the view model whose state this screen shows
     */
    public CreateQuizView(CreateQuizViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        namePanel.add(new JLabel("Quiz Name:"));
        nameField = new JTextField(15);
        namePanel.add(nameField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fetchButton = new JButton("Fetch API Questions");
        saveButton = new JButton("Save Quiz to Database");
        saveButton.setEnabled(false);
        goToPlayButton = new JButton("Go to Play Quiz ▶");

        buttonPanel.add(fetchButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(goToPlayButton);

        topPanel.add(namePanel);
        topPanel.add(buttonPanel);

        listModel = new DefaultListModel<>();
        questionList = new JList<>(listModel);

        statusArea = new JTextArea(4, 20);
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusScroll = new JScrollPane(statusArea);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(questionList), BorderLayout.CENTER);
        add(statusScroll, BorderLayout.SOUTH);

        // Re-enable fetching five seconds after the previous
// fetch finishes.
        Timer fetchCooldown = new Timer(5000, event -> {
            fetchButton.setEnabled(true);
            updateStatusMessage(viewModel.getState());
        });

        fetchCooldown.setRepeats(false);

        fetchButton.addActionListener(e -> {
            if (controller != null && fetchButton.isEnabled()) {

                nameField.setText("");
                saveButton.setEnabled(false);

                // Prevent repeated API requests during the cooldown.
                fetchButton.setEnabled(false);

                try {
                    controller.fetchQuestions("General", 5);

                } finally {
                    // Start the cooldown after fetching finishes.
                    updateStatusMessage(viewModel.getState());
                    fetchCooldown.restart();
                }
            }
        });

        saveButton.addActionListener(e -> {
            if (controller != null) {
                String quizName = nameField.getText().trim();
                controller.saveQuiz(
                        quizName, viewModel.getState().getQuestions());
            }
        });

        goToPlayButton.addActionListener(e -> {
            if (navigateToPlay != null) {
                navigateToPlay.run();
            }
        });

        showState(viewModel.getState());
    }

    /**
     * Displays the current operation status and the
     * API cooldown message when fetching is disabled.
     *
     * @param state the current Create Quiz state
     */
    private void updateStatusMessage(CreateQuizState state) {
        String message = state.getStatusMessage();

        if (!fetchButton.isEnabled()) {
            message += "\nPlease wait up to 5 seconds "
                    + "before fetching new questions.";
        }

        statusArea.setText(message);
    }

    /**
     * Sets the controller that button clicks are sent to.
     * @param controller the Create Quiz controller
     */
    public void setController(CreateQuizController controller) {
        this.controller = controller;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        showState((CreateQuizState) evt.getNewValue());
    }

    private void showState(CreateQuizState state) {
        listModel.clear();
        for (String questionText : state.getQuestionTexts()) {
            listModel.addElement(questionText);
        }

        saveButton.setEnabled(state.canSave());
        updateStatusMessage(state);

        if (state.isSaveSuccessful()) {
            nameField.setText("");
        }
    }

    /**
     * Returns the name used to register this screen with the view manager.
     * @return the view name
     */
    public String getViewName() {
        return viewModel.getViewName();
    }

    /**
     * Sets what happens when the navigation button is clicked.
     * @param navigateToPlay the action to run
     */
    public void setNavigateToPlay(Runnable navigateToPlay) {
        this.navigateToPlay = navigateToPlay;
    }
}
