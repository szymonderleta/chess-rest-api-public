package pl.derleta.chess.controller.handler;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.exceptions.TokenExpiredException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleTokenExpired_expiredToken_shouldReturnUnauthorizedWithErrorResponse() {
        // Arrange
        String errorMessage = "TOKEN_EXPIRED";
        TokenExpiredException exception = new TokenExpiredException(errorMessage);

        // Act
        ResponseEntity<ErrorResponse> response = handler.handleTokenExpired(exception);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        ErrorResponse errorResponse = response.getBody();
        assertThat(errorResponse).isNotNull();
        assertThat(errorResponse.message()).isEqualTo(errorMessage);
        assertThat(errorResponse.error()).isEqualTo("TOKEN_EXPIRED");
        assertThat(errorResponse.timestamp()).isNotNull();
    }

}
