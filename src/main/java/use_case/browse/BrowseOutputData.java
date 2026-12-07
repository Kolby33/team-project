package use_case.browse;

import entity.Quiz;
import entity.Attempt;

import java.util.List;

/** The quizzes and attempts to list on the Browse screen. */
public class BrowseOutputData {

    private final List<Quiz> quizzes;
    private final List<Attempt> attempts;

    /**
     * Creates the output data.
     *
     * @param quizzes the saved quizzes
     * @param attempts the saved attempts
     */
    public BrowseOutputData(List<Quiz> quizzes,
                            List<Attempt> attempts) {
        this.quizzes = List.copyOf(quizzes);
        this.attempts = List.copyOf(attempts);
    }

    public List<Quiz> getQuizzes() {
        return quizzes;
    }

    public List<Attempt> getAttempts() {
        return attempts;
    }
}