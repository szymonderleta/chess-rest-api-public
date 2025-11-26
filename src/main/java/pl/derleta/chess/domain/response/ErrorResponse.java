package pl.derleta.chess.domain.response;

import java.time.LocalDateTime;

public record ErrorResponse(
        String message,
        String error,
        LocalDateTime timestamp)
implements Response {

}
