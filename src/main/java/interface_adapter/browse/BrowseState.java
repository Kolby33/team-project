package interface_adapter.browse;

import java.util.List;

/** What the Browse screen currently shows. */
public class BrowseState {

    private final List<Row> quizzes;
    private final List<Row> attempts;
    private final String errorMessage;

    /** Creates an empty state. */
    public BrowseState() {
        this(List.of(), List.of(), "");
    }

    /**
     * Creates a state.
     *
     * @param quizzes the quiz rows
     * @param attempts the attempt history rows
     * @param errorMessage the error to show, or an empty string
     */
    public BrowseState(
            List<Row> quizzes,
            List<Row> attempts,
            String errorMessage) {

        this.quizzes = List.copyOf(quizzes);
        this.attempts = List.copyOf(attempts);
        this.errorMessage = errorMessage;
    }

    public List<Row> getQuizzes() {
        return quizzes;
    }

    public List<Row> getAttempts() {
        return attempts;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    /** One row of the quiz or attempt table. */
    public static class Row {

        public final String id;
        public final String name;
        public final String detail;
        public final String date;

        /**
         * Creates a row.
         *
         * @param id the id of the quiz or attempt
         * @param name the quiz name
         * @param detail the question count or score
         * @param date the formatted date
         */
        public Row(
                String id,
                String name,
                String detail,
                String date) {

            this.id = id;
            this.name = name;
            this.detail = detail;
            this.date = date;
        }
    }
}
