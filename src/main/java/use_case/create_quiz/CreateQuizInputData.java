package use_case.create_quiz;

/**
 * What the user asked the trivia API for: a category, a difficulty and how many questions.
 */
public class CreateQuizInputData {
    /** Means "don't filter": any category or any difficulty. */
    public static final String ANY = "Any";

    private final String category;
    private final String difficulty;
    private final int amount;

    /**
     * Creates the input data.
     * @param category the category name, or ANY for all categories
     * @param difficulty "easy", "medium" or "hard", or ANY for all difficulties
     * @param amount how many questions to fetch
     */
    public CreateQuizInputData(String category, String difficulty, int amount) {
        this.category = category;
        this.difficulty = difficulty;
        this.amount = amount;
    }

    /**
     * Returns the category name.
     * @return the category name, or ANY
     */
    public String getCategory() {
        return category;
    }

    /**
     * Returns the difficulty.
     * @return "easy", "medium" or "hard", or ANY
     */
    public String getDifficulty() {
        return difficulty;
    }

    /**
     * Returns how many questions to fetch.
     * @return the number of questions
     */
    public int getAmount() {
        return amount;
    }
}
