package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import interface_adapter.create_quiz.CreateQuizController;
import interface_adapter.create_quiz.CreateQuizState;
import interface_adapter.create_quiz.CreateQuizViewModel;

/**
 * The screen where a quiz is created from questions fetched from the trivia API.
 * The user picks a category, a difficulty and how many questions to fetch.
 * It only displays the CreateQuizState and forwards button clicks to the controller.
 *
 * <p>API calls run on a background thread so the window doesn't freeze while waiting,
 * and Fetch is disabled for 5 seconds after each request (the API's rate limit).</p>
 */
public class CreateQuizView extends JPanel implements PropertyChangeListener {
    private static final int DEFAULT_AMOUNT = 10;
    private static final int MAX_AMOUNT = 50;
    private static final int COOLDOWN_MILLIS = 5000;

    private final CreateQuizViewModel viewModel;

    private final JTextField nameField;
    private final JComboBox<String> categoryBox;
    private final JComboBox<String> difficultyBox;
    private final JSpinner amountSpinner;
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

    /** Re-enables fetching five seconds after the previous request finishes. */
    private final Timer fetchCooldown;

    /** True while a request to the API is running. */
    private boolean busy;

    /** True during the 5 seconds after a request, when fetching is disabled. */
    private boolean coolingDown;

    /**
     * Creates the Create Quiz screen and starts listening to its view model.
     * @param viewModel the view model whose state this screen shows
     */
    public CreateQuizView(CreateQuizViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());

        final JPanel topPanel = new JPanel(new GridLayout(3, 1));

        final JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        namePanel.add(new JLabel("Quiz Name:"));
        nameField = new JTextField(15);
        namePanel.add(nameField);

        final JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        categoryBox = new JComboBox<>();
        difficultyBox = new JComboBox<>(CreateQuizState.DIFFICULTIES.toArray(new String[0]));
        amountSpinner = new JSpinner(new SpinnerNumberModel(DEFAULT_AMOUNT, 1, MAX_AMOUNT, 1));
        optionsPanel.add(new JLabel("Category:"));
        optionsPanel.add(categoryBox);
        optionsPanel.add(new JLabel("Difficulty:"));
        optionsPanel.add(difficultyBox);
        optionsPanel.add(new JLabel("Questions:"));
        optionsPanel.add(amountSpinner);

        final JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fetchButton = new JButton("Fetch API Questions");
        saveButton = new JButton("Save Quiz to Database");
        saveButton.setEnabled(false);
        goToPlayButton = new JButton("Go to Play Quiz ▶");
        buttonPanel.add(fetchButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(goToPlayButton);

        topPanel.add(namePanel);
        topPanel.add(optionsPanel);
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

        fetchCooldown = new Timer(COOLDOWN_MILLIS, event -> {
            coolingDown = false;
            showState(viewModel.getState());
        });
        fetchCooldown.setRepeats(false);

        fetchButton.addActionListener(e -> fetchQuestions());
        saveButton.addActionListener(e -> saveQuiz());
        goToPlayButton.addActionListener(e -> {
            if (navigateToPlay != null) {
                navigateToPlay.run();
            }
        });

        // Each time this screen is opened, start a new quiz. The first time, also load the categories.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (!viewModel.getState().areCategoriesLoaded()) {
                    runInBackground("Loading categories...", () -> controller.loadCategories());
                }
                else if (!busy) {
                    nameField.setText("");
                    viewModel.startNewQuiz();
                }
            }
        });

        showState(viewModel.getState());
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
        // The presenter may run on a background thread; Swing must only be updated on its own thread.
        final CreateQuizState state = (CreateQuizState) evt.getNewValue();
        SwingUtilities.invokeLater(() -> {
            if (busy) {
                // A request just finished: wait before allowing the next one.
                busy = false;
                coolingDown = true;
                fetchCooldown.restart();
            }
            showState(state);
        });
    }

    private void fetchQuestions() {
        final String category = (String) categoryBox.getSelectedItem();
        final String difficulty = (String) difficultyBox.getSelectedItem();
        final int amount = (Integer) amountSpinner.getValue();
        nameField.setText("");
        saveButton.setEnabled(false);
        runInBackground("Fetching questions...", () -> controller.fetchQuestions(category, difficulty, amount));
    }

    private void saveQuiz() {
        if (controller != null) {
            controller.saveQuiz(nameField.getText().trim(), viewModel.getState().getQuestions());
        }
    }

    /**
     * Runs a request to the API without freezing the window.
     */
    private void runInBackground(String message, Runnable request) {
        if (controller == null || busy || coolingDown) {
            return;
        }
        busy = true;
        fetchButton.setEnabled(false);
        statusArea.setText(message);
        final Thread worker = new Thread(request, "trivia-api");
        worker.setDaemon(true);
        worker.start();
    }

    private void showState(CreateQuizState state) {
        listModel.clear();
        for (String questionText : state.getQuestionTexts()) {
            listModel.addElement(questionText);
        }

        final Object selectedCategory = categoryBox.getSelectedItem();
        categoryBox.setModel(new DefaultComboBoxModel<>(state.getCategories().toArray(new String[0])));
        if (selectedCategory != null && state.getCategories().contains(selectedCategory)) {
            categoryBox.setSelectedItem(selectedCategory);
        }

        saveButton.setEnabled(state.canSave());
        fetchButton.setEnabled(!busy && !coolingDown);
        updateStatusMessage(state);

        if (state.isSaveSuccessful()) {
            nameField.setText("");
        }
    }

    /**
     * Displays the current status, plus the cooldown message while fetching is disabled.
     * @param state the current Create Quiz state
     */
    private void updateStatusMessage(CreateQuizState state) {
        String message = state.getStatusMessage();
        if (coolingDown) {
            message += "\nPlease wait up to 5 seconds before fetching new questions.";
        }
        statusArea.setText(message);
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

