package pl.derleta.chess.exceptions;

/**
 * Exception thrown when a null domain object is encountered.
 * This exception is a subclass of {@link IllegalArgumentException}.
 */
public class NullDomainObjectException extends IllegalArgumentException {
    public static final String DEFAULT_MESSAGE = "Domain object cannot be null";

    public NullDomainObjectException() {
        super(DEFAULT_MESSAGE);
    }

    public NullDomainObjectException(String message) {
        super(message);
    }

}
