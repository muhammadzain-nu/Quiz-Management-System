package exceptions;

/**
 * Custom exception thrown when a user provides invalid login credentials.
 * Demonstrates: Custom exception handling (part of robust OOP design).
 */
public class InvalidLoginException extends Exception {

    private final String attemptedUsername;

    public InvalidLoginException(String message) {
        super(message);
        this.attemptedUsername = "unknown";
    }

    public InvalidLoginException(String message, String attemptedUsername) {
        super(message);
        this.attemptedUsername = attemptedUsername;
    }

    public InvalidLoginException(String message, String attemptedUsername, Throwable cause) {
        super(message, cause);
        this.attemptedUsername = attemptedUsername;
    }

    /** Returns the username that triggered the exception. */
    public String getAttemptedUsername() {
        return attemptedUsername;
    }

    @Override
    public String toString() {
        return "InvalidLoginException: " + getMessage()
             + " [attempted username: '" + attemptedUsername + "']";
    }
}
