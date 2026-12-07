package use_case.browse;

import entity.Attempt;
import entity.Quiz;

import java.util.List;

/** The storage the Browse use case needs. */
public interface BrowseDataAccessInterface {
    /**
     * Loads every saved quiz.
     *
     * @return the saved quizzes
     */
    List<Quiz> loadAllQuizzes();

    /**
     * Loads every saved attempt.
     *
     * @return the saved attempts
     */
    List<Attempt> loadAllAttempts();

    /**
     * Removes all saved quizzes from persistent storage.
     */
    void clearAllQuizzes();

    /**
     * Removes all previous attempts from persistent storage.
     */
    void clearAllAttempts();
}