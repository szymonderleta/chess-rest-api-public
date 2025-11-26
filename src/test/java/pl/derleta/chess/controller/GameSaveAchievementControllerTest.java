package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.GameSaveAchievementAssembler;
import pl.derleta.chess.controller.assembler.VAchievementProgressAssembler;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.game.save.GameSaveAchievementResponse;
import pl.derleta.chess.domain.response.view.VAchievementProgressResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.factory.AchievementTestFactory;
import pl.derleta.chess.service.game.save.GameSaveAchievementProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSaveAchievementControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private GameSaveAchievementProvider provider;

    @Mock
    private GameSaveAchievementAssembler assembler;

    @Mock
    private VAchievementProgressAssembler progressAssembler;

    @InjectMocks
    private GameSaveAchievementController controller;

    @Test
    void getAchievements_validToken_returnsAchievements() {
        // Arrange
        String accessToken = "valid-token";
        UUID gameSaveId = UUID.randomUUID();
        Integer typeId = 1;

        GameSaveAchievement achievement = AchievementTestFactory.createGameSaveAchievement();
        GameSaveAchievementResponse response = AchievementTestFactory.createGameSaveAchievementResponse();

        when(tokenProvider.isValid(accessToken)).thenReturn(true);
        when(provider.findByGameSaveIdAndTypeId(gameSaveId, typeId)).thenReturn(List.of(achievement));
        when(assembler.toModel(achievement)).thenReturn(response);

        // Act
        ResponseEntity<?> result = controller.getAchievements(accessToken, gameSaveId, typeId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isInstanceOf(CollectionModel.class);

        @SuppressWarnings("unchecked")
        CollectionModel<GameSaveAchievementResponse> collectionModel =
                (CollectionModel<GameSaveAchievementResponse>) result.getBody();

        assertNotNull(collectionModel);
        assertThat(collectionModel.getContent())
                .hasSize(1)
                .first()
                .isEqualTo(response);

        verify(tokenProvider).isValid(accessToken);
        verify(provider).findByGameSaveIdAndTypeId(gameSaveId, typeId);
        verify(assembler).toModel(achievement);
    }

    @Test
    void getAchievements_invalidToken_returnsForbidden() {
        // Arrange
        String accessToken = "invalid-token";
        UUID gameSaveId = UUID.randomUUID();
        Integer typeId = 1;

        when(tokenProvider.isValid(accessToken)).thenReturn(false);

        // Act
        ResponseEntity<?> result = controller.getAchievements(accessToken, gameSaveId, typeId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(result.getBody()).isNull();

        verify(tokenProvider).isValid(accessToken);
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void getAchievements_nullParameters_returnsNotFound() {
        // Arrange
        String accessToken = "valid-token";
        when(tokenProvider.isValid(accessToken)).thenReturn(true);

        // Act
        ResponseEntity<?> result = controller.getAchievements(accessToken, null, null);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(result.getBody()).isInstanceOf(ErrorResponse.class);

        ErrorResponse errorResponse = (ErrorResponse) result.getBody();
        assertNotNull(errorResponse);
        assertThat(errorResponse.error())
                .isEqualTo(ResponseErrorType.GAME_SAVE_ACHIEVEMENT_GROUP_DOESNT_EXIST.getErrorCode());
        assertThat(errorResponse.message())
                .isEqualTo(ResponseErrorType.GAME_SAVE_ACHIEVEMENT_GROUP_DOESNT_EXIST.getInfo());

        verify(tokenProvider).isValid(accessToken);
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void getAchievements_emptyResults_returnsEmptyCollection() {
        // Arrange
        String accessToken = "valid-token";
        UUID gameSaveId = UUID.randomUUID();
        Integer typeId = 1;

        when(tokenProvider.isValid(accessToken)).thenReturn(true);
        when(provider.findByGameSaveIdAndTypeId(gameSaveId, typeId)).thenReturn(List.of());

        // Act
        ResponseEntity<?> result = controller.getAchievements(accessToken, gameSaveId, typeId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isInstanceOf(CollectionModel.class);

        @SuppressWarnings("unchecked")
        CollectionModel<GameSaveAchievementResponse> collectionModel =
                (CollectionModel<GameSaveAchievementResponse>) result.getBody();

        assertNotNull(collectionModel);
        assertThat(collectionModel.getContent()).isEmpty();

        verify(tokenProvider).isValid(accessToken);
        verify(provider).findByGameSaveIdAndTypeId(gameSaveId, typeId);
        verifyNoInteractions(assembler);
    }

    @Test
    void getAchievementProgress_validToken_returnsProgress() {
        // Arrange
        String accessToken = "valid-token";
        UUID gameSaveId = UUID.randomUUID();

        VAchievementProgress progress = AchievementTestFactory.createVAchievementProgress();
        VAchievementProgressResponse response = AchievementTestFactory.createVAchievementProgressResponse();

        when(tokenProvider.isValid(accessToken)).thenReturn(true);
        when(provider.findProgressByGameSaveId(gameSaveId)).thenReturn(progress);
        when(progressAssembler.toModel(progress)).thenReturn(response);

        // Act
        ResponseEntity<?> result = controller.getAchievementProgress(accessToken, gameSaveId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isInstanceOf(VAchievementProgressResponse.class);
        assertThat(result.getBody()).isEqualTo(response);

        verify(tokenProvider).isValid(accessToken);
        verify(provider).findProgressByGameSaveId(gameSaveId);
        verify(progressAssembler).toModel(progress);
    }

    @Test
    void getAchievementProgress_invalidToken_returnsForbidden() {
        // Arrange
        String accessToken = "invalid-token";
        UUID gameSaveId = UUID.randomUUID();

        when(tokenProvider.isValid(accessToken)).thenReturn(false);

        // Act
        ResponseEntity<?> result = controller.getAchievementProgress(accessToken, gameSaveId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(result.getBody()).isNull();

        verify(tokenProvider).isValid(accessToken);
        verifyNoInteractions(provider, progressAssembler);
    }

    @Test
    void getAchievementProgress_nullGameSaveId_returnsNotFound() {
        // Arrange
        String accessToken = "valid-token";
        when(tokenProvider.isValid(accessToken)).thenReturn(true);

        // Act
        ResponseEntity<?> result = controller.getAchievementProgress(accessToken, null);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(result.getBody()).isInstanceOf(ErrorResponse.class);

        ErrorResponse errorResponse = (ErrorResponse) result.getBody();
        assertNotNull(errorResponse);
        assertThat(errorResponse.error())
                .isEqualTo(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getErrorCode());
        assertThat(errorResponse.message())
                .isEqualTo(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getInfo());

        verify(tokenProvider).isValid(accessToken);
        verifyNoInteractions(provider, progressAssembler);
    }

}