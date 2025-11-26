package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.PlayerProfileDataAssembler;
import pl.derleta.chess.domain.model.profile.PlayerProfileData;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.Response;
import pl.derleta.chess.domain.response.profile.PlayerProfileDataResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.factory.PlayerProfileDataTestFactory;
import pl.derleta.chess.service.profile.PlayerProfileDataProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerProfileDataControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private PlayerProfileDataProvider provider;

    @Mock
    private PlayerProfileDataAssembler assembler;

    @InjectMocks
    private PlayerProfileDataController controller;

    @Test
    void getLatest_returnsForbidden_whenAccessTokenIsInvalid() {
        // Arrange
        when(tokenProvider.isValid("invalidToken")).thenReturn(false);

        // Act
        ResponseEntity<Response> response = controller.getLatest("invalidToken", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void getLatest_returnsNotFound_whenAnyIdIsNull() {
        // Arrange
        when(tokenProvider.isValid("validToken")).thenReturn(true);

        // Act
        ResponseEntity<Response> response = controller.getLatest("validToken", null, UUID.randomUUID(), UUID.randomUUID());

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertInstanceOf(ErrorResponse.class, response.getBody());
        ErrorResponse error = (ErrorResponse) response.getBody();
        assertEquals(ResponseErrorType.PLAYER_PROFILE_DATA_DOESNT_EXIST.getErrorCode(), error.error());
    }

    @Test
    void getLatest_returnsOk_withResponse_whenParametersAreValid() {
        // Arrange
        when(tokenProvider.isValid("validToken")).thenReturn(true);
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        PlayerProfileData mockData = PlayerProfileDataTestFactory.createPlayerProfileData();
        PlayerProfileDataResponse mockResponse = mock(PlayerProfileDataResponse.class);

        when(provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, seasonId, playerId)).thenReturn(mockData);
        when(assembler.toModel(mockData)).thenReturn(mockResponse);

        // Act
        ResponseEntity<Response> response = controller.getLatest("validToken", gameSaveId, seasonId, playerId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }

}
