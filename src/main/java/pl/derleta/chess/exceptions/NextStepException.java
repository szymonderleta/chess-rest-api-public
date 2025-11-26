package pl.derleta.chess.exceptions;

/**
 * Exception thrown when there is an issue with determining the next step in a process.
 * This exception is a subclass of {@link RuntimeException}.
 */
public class NextStepException extends RuntimeException {
    public NextStepException(String message) {
        super(message);
    }
}
