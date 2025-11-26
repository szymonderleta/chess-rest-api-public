package pl.derleta.chess.exceptions;

/**
 * Exception thrown when a token has expired.
 * This exception is a subclass of {@link RuntimeException}.
 */
public class TokenExpiredException extends RuntimeException {
    public TokenExpiredException(String message) {
        super(message);
    }
}
