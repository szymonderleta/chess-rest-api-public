package pl.derleta.chess.exceptions;

/**
 * Exception thrown when a mapper returns a null response.
 * This exception is a subclass of {@link IllegalStateException}.
 */
public class MapperNullResponseException extends IllegalStateException {
    private static final String DEFAULT_MESSAGE = "Mapper returned null response";

    public MapperNullResponseException() {
        super(DEFAULT_MESSAGE);
    }

    public MapperNullResponseException(String entityId) {
        super(String.format("Mapper failed to create response for entity with ID: %s", entityId));
    }
}
