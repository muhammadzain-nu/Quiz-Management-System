package exceptions;

/**
 * Custom exception thrown when a requested question cannot be found.
 * Demonstrates: Custom exception handling in quiz logic.
 */
public class QuestionNotFoundException extends Exception {

    private final int questionId;

    public QuestionNotFoundException(String message) {
        super(message);
        this.questionId = -1;
    }

    public QuestionNotFoundException(int questionId) {
        super("Question with ID " + questionId + " was not found.");
        this.questionId = questionId;
    }

    public QuestionNotFoundException(String message, int questionId) {
        super(message);
        this.questionId = questionId;
    }

    public QuestionNotFoundException(String message, int questionId, Throwable cause) {
        super(message, cause);
        this.questionId = questionId;
    }

    /** Returns the ID of the question that was not found. */
    public int getQuestionId() {
        return questionId;
    }

    @Override
    public String toString() {
        return "QuestionNotFoundException: " + getMessage()
             + (questionId != -1 ? " [questionId: " + questionId + "]" : "");
    }
}
