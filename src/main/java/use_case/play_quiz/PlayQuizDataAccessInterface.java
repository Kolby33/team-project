package use_case.play_quiz;

import entity.Attempt;
import entity.Quiz;

import java.util.Optional;

/** The storage the Play Quiz use case needs. */
public interface PlayQuizDataAccessInterface {
    /**
     * Finds a saved quiz.
     *
     * @param quizId the id of the quiz
     * @return the quiz, or empty if there is none with that id
     */
    Optional<Quiz> findQuizById(String quizId);

    /**
     * Saves a completed attempt.
     *
     * @param attempt the attempt to save
     */
    void saveAttempt(Attempt attempt);
}