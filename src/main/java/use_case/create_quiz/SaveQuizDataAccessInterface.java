package use_case.create_quiz;

import entity.Quiz;

public interface SaveQuizDataAccessInterface {

    void saveQuiz(Quiz quiz);

    /**
     * Checks whether a quiz with the given name
     * already exists in storage.
     *
     * @param name the quiz name to check
     * @return true if the name is already used
     */
    boolean quizNameExists(String name);
}