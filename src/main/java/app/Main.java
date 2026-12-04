
package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import data_access.JsonQuizDataAccessObject;
import data_access.OpenTriviaGateway;

/**
 * Starts the app. Quizzes and attempts are stored in data/quizzes.json and
 * data/attempts.json, so they are kept between runs.
 *
 * The Browse and Play Quiz integration from Mohammed's PR #19 is retained.
 * Sarah's Create Quiz use case (PR #8) is added using the Open Trivia API
 * gateway and the shared JSON data access object from Use Case 4.
 */
public class Main {

  public static void main(String[] args) {
    final JsonQuizDataAccessObject quizDataAccessObject = new JsonQuizDataAccessObject();

    // Create the API gateway for Sarah's Create Quiz use case.
    final OpenTriviaGateway apiGateway = new OpenTriviaGateway();

    SwingUtilities.invokeLater(() -> {
      // Use the same JSON DAO for Play Quiz, Browse and saving created quizzes.
      final JFrame application = new AppBuilder(
              quizDataAccessObject, quizDataAccessObject, apiGateway, quizDataAccessObject)
              .addBrowseView()
              .addPlayQuizView()
              .addBrowseUseCase()
              .addPlayQuizUseCase()
              .addCreateQuizView()
              .addCreateQuizUseCase()
              .build();
      application.setSize(640, 420);
      application.setLocationRelativeTo(null);
      application.setVisible(true);
    });
  }
}
