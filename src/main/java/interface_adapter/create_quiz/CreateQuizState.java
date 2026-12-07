package interface_adapter.create_quiz;

import java.util.ArrayList;
import java.util.List;

import entity.Question;

/**
 * Everything the Create Quiz screen needs to show.
 */
public class CreateQuizState {
    /** The choice that means "don't filter". */
    public static final String ANY = "Any";

    /** The difficulties the user can choose from. */
    public static final List<String> DIFFICULTIES = List.of(ANY, "easy", "medium", "hard");

    private List<Question> questions = new ArrayList<>();
    private List<String> questionTexts = new ArrayList<>();
    private String statusMessage = "Ready.";
    private boolean canSave;
    private boolean saveSuccessful;
    private List<String> categories = new ArrayList<>(List.of(ANY));
    private boolean categoriesLoaded;

    /**
     * Returns the fetched questions, which are passed back when the quiz is saved.
     * @return the fetched questions
     */
    public List<Question> getQuestions() {
        return questions;
    }

    /**
     * Sets the fetched questions.
     * @param questions the fetched questions
     */
    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    /**
     * Returns the question texts to list on screen.
     * @return the question texts
     */
    public List<String> getQuestionTexts() {
        return questionTexts;
    }

    /**
     * Sets the question texts to list on screen.
     * @param questionTexts the question texts
     */
    public void setQuestionTexts(List<String> questionTexts) {
        this.questionTexts = questionTexts;
    }

    /**
     * Returns the message shown in the status area.
     * @return the status message
     */
    public String getStatusMessage() {
        return statusMessage;
    }

    /**
     * Sets the message shown in the status area.
     * @param statusMessage the status message
     */
    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    /**
     * Returns whether the Save button should be enabled.
     * @return true if there are questions to save
     */
    public boolean canSave() {
        return canSave;
    }

    /**
     * Sets whether the Save button should be enabled.
     * @param canSave true if there are questions to save
     */
    public void setCanSave(boolean canSave) {
        this.canSave = canSave;
    }

    /**
     * Returns whether the latest operation successfully
     * saved a quiz.
     *
     * @return true if a quiz was successfully saved
     */
    public boolean isSaveSuccessful() {
        return saveSuccessful;
    }

    /**
     * Sets the result of the save operation.
     *
     * @param saveSuccessful whether saving succeeded
     */
    public void setSaveSuccessful(boolean saveSuccessful) {
        this.saveSuccessful = saveSuccessful;
    }

    /**
     * Returns the categories the user can choose from, starting with "Any".
     * @return the category names
     */
    public List<String> getCategories() {
        return categories;
    }

    /**
     * Sets the categories the user can choose from.
     * @param categories the category names, starting with "Any"
     */
    public void setCategories(List<String> categories) {
        this.categories = categories;
    }

    /**
     * Returns whether the categories have been loaded (or loading was tried).
     * @return true once the categories have been loaded
     */
    public boolean areCategoriesLoaded() {
        return categoriesLoaded;
    }

    /**
     * Sets whether the categories have been loaded.
     * @param categoriesLoaded true once the categories have been loaded
     */
    public void setCategoriesLoaded(boolean categoriesLoaded) {
        this.categoriesLoaded = categoriesLoaded;
    }
}