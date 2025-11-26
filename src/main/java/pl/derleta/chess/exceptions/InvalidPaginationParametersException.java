package pl.derleta.chess.exceptions;

/**
 * Exception thrown when invalid pagination parameters are provided.
 * This exception is a subclass of {@link IllegalArgumentException}.
 */
public class InvalidPaginationParametersException extends IllegalArgumentException {
    public static final String NULL_PAGE = "page cannot be null";
    public static final String NULL_SIZE = "size cannot be null";
    public static final String INVALID_SIZE = "size cannot be less than 1";

    public InvalidPaginationParametersException(String message) {
        super(message);
    }
}
