package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.exceptions.TokenExpiredException;
import pl.derleta.chess.service.token.TokenProvider;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TokenControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @InjectMocks
    private TokenController tokenController;

    @Test
    void isValid_validToken_returnsTrue() {
        // Arrange
        String validToken = "valid-token";
        when(tokenProvider.isValid(validToken)).thenReturn(true);

        // Act
        ResponseEntity<Boolean> response = tokenController.isValid(validToken);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Boolean.TRUE, response.getBody());
        verify(tokenProvider, times(1)).isValid(validToken);
    }

    @Test
    void isValid_invalidToken_returnsFalse() {
        // Arrange
        String invalidToken = "invalid-token";
        when(tokenProvider.isValid(invalidToken)).thenReturn(false);

        // Act
        ResponseEntity<Boolean> response = tokenController.isValid(invalidToken);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotEquals(Boolean.TRUE, response.getBody());
        verify(tokenProvider, times(1)).isValid(invalidToken);
    }

    @Test
    void isValid_expiredToken_throwsTokenExpiredException() {
        // Arrange
        String expiredToken = "expired-token";
        when(tokenProvider.isValid(expiredToken))
                .thenThrow(new TokenExpiredException("TOKEN_EXPIRED"));

        // Act & Assert
        assertThrows(TokenExpiredException.class,
                () -> tokenController.isValid(expiredToken));
        verify(tokenProvider).isValid(expiredToken);
        verify(tokenProvider, never()).getUserId(any());
    }

}
