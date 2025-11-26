package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.GameSaveHistoryAssembler;
import pl.derleta.chess.domain.model.game.save.GameSaveHistorySeason;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.game.save.GameSaveHistorySeasonResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.factory.GameSaveTestFactory;
import pl.derleta.chess.service.game.save.GameSaveHistoryProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSaveHistoryControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private GameSaveHistoryProvider historyProvider;

    @Mock
    private GameSaveHistoryAssembler assembler;

    @InjectMocks
    private GameSaveHistoryController controller;

    private final String validToken = "valid-token";
    private final UUID gameSaveId = UUID.randomUUID();
    private final UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

    @Test
    void getHistorySeasons_validTokenAndData_returnsOkResponse() {
        // Arrange
        when(tokenProvider.isValid(validToken)).thenReturn(true);

        GameSaveHistorySeason model = GameSaveTestFactory.createGameSaveHistorySeason();
        Page<GameSaveHistorySeason> page = new PageImpl<>(List.of(model));
        when(historyProvider.getPageSeason(gameSaveId, playerId, 0, 10)).thenReturn(page);

        PagedModel<GameSaveHistorySeasonResponse> pagedModel = PagedModel.of(
                List.of(new GameSaveHistorySeasonResponse()),
                new PagedModel.PageMetadata(10, 0, 1)
        );
        when(assembler.toPagedModel(page)).thenReturn(pagedModel);

        // Act
        ResponseEntity<?> response = controller.getHistorySeasons(validToken, gameSaveId, playerId, 0, 10);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(pagedModel);

        verify(tokenProvider).isValid(validToken);
        verify(historyProvider).getPageSeason(gameSaveId, playerId, 0, 10);
        verify(assembler).toPagedModel(page);
    }

    @Test
    void getHistorySeasons_invalidToken_returnsForbidden() {
        // Arrange
        when(tokenProvider.isValid(validToken)).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.getHistorySeasons(validToken, gameSaveId, playerId, 0, 10);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNull();

        verify(tokenProvider).isValid(validToken);
        verifyNoMoreInteractions(tokenProvider, historyProvider, assembler);
    }

    @Test
    void getHistorySeasons_emptyPage_returnsNotFound() {
        // Arrange
        when(tokenProvider.isValid(validToken)).thenReturn(true);
        when(historyProvider.getPageSeason(gameSaveId, playerId, 0, 10))
                .thenReturn(Page.empty());

        // Act
        ResponseEntity<?> response = controller.getHistorySeasons(validToken, gameSaveId, playerId, 0, 10);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);

        ErrorResponse errorResponse = (ErrorResponse) response.getBody();
        assertNotNull(errorResponse);
        assertThat(errorResponse.error())
                .isEqualTo(ResponseErrorType.GAME_SAVE_HISTORY_SEASON_DOESNT_EXIST.getErrorCode());

        verify(tokenProvider).isValid(validToken);
        verify(historyProvider).getPageSeason(gameSaveId, playerId, 0, 10);
        verifyNoInteractions(assembler);
    }

    @Test
    void getHistorySeasons_defaultPaginationValues_usesCorrectDefaults() {
        // Arrange
        when(tokenProvider.isValid(validToken)).thenReturn(true);

        GameSaveHistorySeason season = GameSaveTestFactory.createGameSaveHistorySeason();
        Page<GameSaveHistorySeason> page = new PageImpl<>(List.of(season));
        when(historyProvider.getPageSeason(gameSaveId, playerId, null, null)).thenReturn(page);

        PagedModel<GameSaveHistorySeasonResponse> pagedModel = PagedModel.of(
                List.of(new GameSaveHistorySeasonResponse()),
                new PagedModel.PageMetadata(10, 0, 1)
        );
        when(assembler.toPagedModel(page)).thenReturn(pagedModel);

        // Act
        ResponseEntity<?> response = controller.getHistorySeasons(validToken, gameSaveId, playerId, null, null);

        // Assert
        verify(historyProvider).getPageSeason(gameSaveId, playerId, null, null);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

}