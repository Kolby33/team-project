package entity;

import java.util.List;

/** One completed play of a quiz. */
public class Attempt {
    private final String id;
    private final String quizId;
    private final String quizName;
    private final List<Question> questions;   // snapshot of the quiz at play time
    private final List<Integer> chosenIndexes; // -1 means the question was skipped
    private final int score;
    private final long completedAt;           // epoch millis

    /**
     * Creates a record of a completed attempt.
     *
     * @param id the unique id of this attempt
     * @param quizId the id of the quiz that was played
     * @param quizName the name of that quiz
     * @param questions the questions as they were when the quiz was played
     * @param chosenIndexes the chosen answer for each question, or -1 if it was skipped
     * @param score the number of correct answers
     * @param completedAt when the attempt finished, in epoch milliseconds
     */
    public Attempt(String id, String quizId, String quizName, List<Question> questions,
                   List<Integer> chosenIndexes, int score, long completedAt) {
        this.id = id;
        this.quizId = quizId;
        this.quizName = quizName;
        this.questions = List.copyOf(questions);
        this.chosenIndexes = List.copyOf(chosenIndexes);
        this.score = score;
        this.completedAt = completedAt;
    }

    public String getId() {
        return id;
    }

    public String getQuizId() {
        return quizId;
    }

    public String getQuizName() {
        return quizName;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public List<Integer> getChosenIndexes() {
        return chosenIndexes;
    }

    public int getScore() {
        return score;
    }

    public long getCompletedAt() {
        return completedAt;
    }
}