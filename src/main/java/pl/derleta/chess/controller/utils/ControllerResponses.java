package pl.derleta.chess.controller.utils;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.domain.response.ErrorResponse;

import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Utility class for creating standardized HTTP responses.
 */
public final class ControllerResponses {

    // Private constructor to prevent instantiation of this utility class.
    private ControllerResponses() {
    }

    /**
     * Generates an HTTP response based on the presence of a valid game save ID and the result of a finder function.
     *
     * @param <T>           The type of the entity returned by the finder function.
     * @param <R>           The type of the response body after transformation.
     * @param gameSaveId    The unique identifier of the game save. If null, a NOT_FOUND response is returned.
     * @param finder        A function that retrieves an entity based on the provided gameSaveId.
     * @param toModel       A function that transforms the retrieved entity into the desired response body.
     * @param errorSupplier A supplier that provides an error response when the gameSaveId is null or the entity is not found.
     * @return A ResponseEntity containing the transformed response body with an OK status, or an error response with a NOT_FOUND status.
     */
    public static <T, R> ResponseEntity<?> okOrNotFound(
            UUID gameSaveId,
            Function<UUID, T> finder,
            Function<T, R> toModel,
            Supplier<ErrorResponse> errorSupplier
    ) {
        if (gameSaveId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(errorSupplier.get());
        }
        T result = finder.apply(gameSaveId);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(errorSupplier.get());
        }
        R response = toModel.apply(result);
        return ResponseEntity.ok(response);
    }

}
