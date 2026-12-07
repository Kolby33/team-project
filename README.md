# Trivia Studio

Trivia Studio is a desktop quiz app. You can build your own trivia quizzes from a large bank of
ready-made questions, play them one question at a time, and then see exactly which answers you got
right or wrong. Your quizzes and scores are saved, so you can come back later, replay a quiz, and
see how you did before.

## What you can do

- **Create a quiz:** choose a topic, a difficulty and how many questions you want, look them over,
  give the quiz a name and save it.
- **Play a quiz:** answer one question at a time with a progress bar, skip questions, leave part-way
  (after confirming), use the keyboard, and play again when you're done.
- **View your results:** see your score and, for every question, your answer next to the correct one.
- **Browse:** see all your saved quizzes and past attempts, sort them, and clear them when you want
  a fresh start.

## User stories

| User story | Use case | Lead |
| --- | --- | --- |
| As a quiz creator, I want to build a quiz from trivia questions on a topic and difficulty I choose, so that I have a saved quiz ready for someone to play. | 1: Create a quiz | Sarah Hamdi |
| As a quiz player, I want to answer a saved quiz one question at a time with a progress indicator, so that I can test my knowledge and see my score. | 2: Play a quiz | Mohammed Aljelaidan |
| As a quiz player, I want to see a breakdown of my answers after finishing a quiz so that I know my score and which questions I got wrong. | 3: View results | Kolby Katz |
| As a quiz player, I want to see my saved quizzes and past attempts so that I can replay a quiz or check how I did before. | 4: Browse saved quizzes and history | Sophie Wang |

## Screenshots

| Browse your quizzes | Create a quiz |
| --- | --- |
| ![Browse screen](docs/screenshots/browse.png) | ![Create Quiz screen](docs/screenshots/create-quiz.png) |
| **Play a quiz** | **View results** |
| ![Play Quiz screen](docs/screenshots/play-quiz.png) | ![View Results screen](docs/screenshots/results.png) |

## API: Open Trivia Database

Questions come from the [Open Trivia Database](https://opentdb.com/), a free, community-made
collection of multiple-choice trivia questions. It means quiz creators don't have to write their own
questions.

How we use it:

- **Topics:** `https://opentdb.com/api_category.php` gives the list of categories shown in the
  Category menu.
- **Questions:** `https://opentdb.com/api.php` with `amount` (1 to 50), `category`, `difficulty`
  (easy, medium or hard) and `type=multiple`. We ask for `encode=url3986` so special characters
  (quotes, accents) come through correctly.
- **Errors:** the API's response codes become clear messages, for example when there aren't enough
  questions for a topic and difficulty.
- **Rate limit:** the API allows one request every 5 seconds, so the Fetch button waits 5 seconds
  between requests.
- No API key is needed. Question content is licensed under
  [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).

## Saving data

Quizzes and attempts are stored as JSON in `data/quizzes.json` and `data/attempts.json`. They are
loaded when the app starts and saved whenever something changes, so everything is still there the
next time you open the app.

## Running the app

1. Install a JDK (Java 11 or newer). Maven is built into IntelliJ IDEA.
2. Open the project in IntelliJ IDEA.
3. Run `src/main/java/app/Main.java`.

An internet connection is only needed to create new quizzes; playing, results and browsing work offline.

- Run the tests: `mvn test` (or right-click `src/test/java` → Run 'All Tests').
- Check code style: `mvn checkstyle:check` (rules are in `checkstyle.xml`).

## How the code is organized

The project follows Clean Architecture: inner layers never depend on outer ones.

| Package | Layer | What's in it |
| --- | --- | --- |
| `entity` | Entities | `Quiz`, `Question`, `Attempt` |
| `use_case` | Use cases | One package per use case: interactors, input/output boundaries, data access interfaces |
| `interface_adapter` | Interface adapters | Controllers, presenters, view models and states |
| `view` | Frameworks & drivers | The Swing screens |
| `data_access` | Frameworks & drivers | JSON storage and the Open Trivia Database gateway |
| `app` | Composition root | `AppBuilder` and `Main`, which create and connect everything |

## Team

| Name | GitHub |
| --- | --- |
| Sarah Hamdi | S4r4h-H |
| Mohammed Aljelaidan | Aljelaidan |
| Kolby Katz | Kolby33 |
| Sophie Wang | Radicalsign2713 |