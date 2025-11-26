package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.GameSaveAwardAssembler;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.game.save.GameSaveAwardResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.factory.AwardTestFactory;
import pl.derleta.chess.service.game.save.GameSaveAwardProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSaveAwardControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private GameSaveAwardProvider provider;

    @Mock
    private GameSaveAwardAssembler assembler;

    @InjectMocks
    private GameSaveAwardController controller;

    @Test
    void findByGameSaveIdAndSeasonId_validToken_returnsAwards() {
        // Arrange
        String accessToken = "valid-token";
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        GameSaveAward award = AwardTestFactory.createGameSaveAward();
        GameSaveAwardResponse response = GameSaveAwardResponse.builder()
                .id(award.id())
                .gameSaveId(award.gameSaveId())
                .seasonId(award.seasonId())
                .award(award.award())
                .bestPlayer(award.bestPlayer())
                .bestScore(award.bestScore())
                .playerScore(award.playerScore())
                .createdAt(award.createdAt())
                .updatedAt(award.updatedAt())
                .build();

        when(tokenProvider.isValid(accessToken)).thenReturn(true);
        when(provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId)).thenReturn(List.of(award));
        when(assembler.toModel(award)).thenReturn(response);

        // Act
        ResponseEntity<?> result = controller.findByGameSaveIdAndSeasonId(accessToken, gameSaveId, seasonId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isInstanceOf(CollectionModel.class);

        @SuppressWarnings("unchecked")
        CollectionModel<GameSaveAwardResponse> collectionModel =
                (CollectionModel<GameSaveAwardResponse>) result.getBody();

        assertNotNull(collectionModel);
        assertThat(collectionModel.getContent())
                .hasSize(1)
                .first()
                .isEqualTo(response);

        verify(tokenProvider).isValid(accessToken);
        verify(provider).findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        verify(assembler).toModel(award);
    }

    @Test
    void findByGameSaveIdAndSeasonId_invalidToken_returnsForbidden() {
        // Arrange
        String accessToken = "invalid-token";
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        when(tokenProvider.isValid(accessToken)).thenReturn(false);

        // Act
        ResponseEntity<?> result = controller.findByGameSaveIdAndSeasonId(accessToken, gameSaveId, seasonId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(result.getBody()).isNull();

        verify(tokenProvider).isValid(accessToken);
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByGameSaveIdAndSeasonId_nullParameters_returnsNotFound() {
        // Arrange
        String accessToken = "valid-token";
        when(tokenProvider.isValid(accessToken)).thenReturn(true);

        // Act
        ResponseEntity<?> result = controller.findByGameSaveIdAndSeasonId(accessToken, null, null);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(result.getBody()).isInstanceOf(ErrorResponse.class);

        ErrorResponse errorResponse = (ErrorResponse) result.getBody();
        assertNotNull(errorResponse);
        assertThat(errorResponse.error())
                .isEqualTo(ResponseErrorType.GAME_SAVE_AWARD_GROUP_DOESNT_EXIST.getErrorCode());
        assertThat(errorResponse.message())
                .isEqualTo(ResponseErrorType.GAME_SAVE_AWARD_GROUP_DOESNT_EXIST.getInfo());

        verify(tokenProvider).isValid(accessToken);
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByGameSaveIdAndSeasonId_emptyResults_returnsEmptyCollection() {
        // Arrange
        String accessToken = "valid-token";
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        when(tokenProvider.isValid(accessToken)).thenReturn(true);
        when(provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId)).thenReturn(List.of());

        // Act
        ResponseEntity<?> result = controller.findByGameSaveIdAndSeasonId(accessToken, gameSaveId, seasonId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isInstanceOf(CollectionModel.class);

        @SuppressWarnings("unchecked")
        CollectionModel<GameSaveAwardResponse> collectionModel =
                (CollectionModel<GameSaveAwardResponse>) result.getBody();

        assertNotNull(collectionModel);
        assertThat(collectionModel.getContent()).isEmpty();

        verify(tokenProvider).isValid(accessToken);
        verify(provider).findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        verifyNoInteractions(assembler);
    }
}
