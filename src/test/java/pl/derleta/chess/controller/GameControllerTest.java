package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.GameAssembler;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.response.game.GameResponse;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameControllerTest {

    @Mock
    Page<Game> page;

    @Mock
    PagedModel<GameResponse> pagedModel;

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private GameProvider provider;

    @Mock
    private GameAssembler assembler;

    @Mock
    private PagedResourcesAssembler<Game> pagedResourcesAssembler;

    @InjectMocks
    private GameController controller;

    @Test
    void getFinishedGames_returnsForbidden_whenAccessTokenIsInvalid() {
        // Arrange
        when(tokenProvider.isValid("invalidToken")).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.getFinishedGames("invalidToken", UUID.randomUUID(), UUID.randomUUID(), 10, 0, pagedResourcesAssembler);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void getFinishedGames_returnsNotFound_whenGameSaveIdOrPlayerIdIsNull() {
        // Arrange
        when(tokenProvider.isValid("validToken")).thenReturn(true);

        // Act
        ResponseEntity<?> response = controller.getFinishedGames("validToken", null, UUID.randomUUID(), 10, 0, pagedResourcesAssembler);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void getFinishedGames_returnsOk_withPagedModel_whenParametersAreValid() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(tokenProvider.isValid("validToken")).thenReturn(true);
        when(provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, playerId, 0, 10)).thenReturn(page);
        when(assembler.toPagedModel(page, pagedResourcesAssembler)).thenReturn(pagedModel);

        // Act
        ResponseEntity<?> response = controller.getFinishedGames("validToken", gameSaveId, playerId, 10, 0, pagedResourcesAssembler);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(pagedModel, response.getBody());
    }

    @Test
    void getGamesByDate_returnsForbidden_whenAccessTokenIsInvalid() {
        // Arrange
        when(tokenProvider.isValid("invalidToken")).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.getGamesByDate("invalidToken", UUID.randomUUID(), UUID.randomUUID(), "2023-01-01", "2023-12-31");

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void getGamesByDate_returnsNotFound_whenGameSaveIdOrPlayerIdIsNull() {
        // Arrange
        when(tokenProvider.isValid("validToken")).thenReturn(true);

        // Act
        ResponseEntity<?> response = controller.getGamesByDate("validToken", null, UUID.randomUUID(), "2023-01-01", "2023-12-31");

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void getGamesByDate_returnsOk_withMappedGames_whenParametersAreValid() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        var games = List.of(mock(Game.class));
        var responses = List.of(mock(GameResponse.class));

        when(tokenProvider.isValid("validToken")).thenReturn(true);
        when(provider.findByGameSaveIdAndPlayerIdAndDateBetween(
                eq(gameSaveId), eq(playerId), any(), any())).thenReturn(games);
        when(assembler.toModel(games)).thenReturn(responses);

        // Act
        ResponseEntity<?> response = controller.getGamesByDate("validToken", gameSaveId, playerId, "2023-01-01", "2023-12-31");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(responses, response.getBody());
    }

}
