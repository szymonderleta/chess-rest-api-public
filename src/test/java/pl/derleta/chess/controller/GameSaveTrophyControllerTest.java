package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.GameSaveTrophyAssembler;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.game.save.GameSaveSeasonResponse;
import pl.derleta.chess.domain.response.game.save.GameSaveTrophyResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.factory.TrophyTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapperImpl;
import pl.derleta.chess.service.game.save.GameSaveTrophyProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSaveTrophyControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private GameSaveTrophyProvider provider;

    @Mock
    private GameSaveTrophyAssembler assembler;

    @InjectMocks
    private GameSaveTrophyController controller;

    GameSaveSeasonMapper seasonMapper = new GameSaveSeasonMapperImpl();

    @Test
    void findByGameSaveId_validToken_returnsTrophies() {
        // Arrange
        String accessToken = "valid-token";
        UUID gameSaveId = UUID.randomUUID();

        GameSaveTrophy model = TrophyTestFactory.createGameSaveTrophy();
        GameSaveSeasonResponse seasonResponse = seasonMapper.toResponse(model.firstSeason());
        GameSaveTrophyResponse response = GameSaveTrophyResponse.builder()
                .id(model.id())
                .gameSaveId(model.gameSaveId())
                .trophy(model.trophy())
                .bestPlace(model.bestPlace())
                .times(model.times())
                .firstSeason(seasonResponse)
                .createdAt(model.createdAt())
                .updatedAt(model.updatedAt())
                .build();

        when(tokenProvider.isValid(accessToken)).thenReturn(true);
        when(provider.findByGameSaveId(gameSaveId)).thenReturn(List.of(model));
        when(assembler.toModel(model)).thenReturn(response);

        // Act
        ResponseEntity<?> result = controller.findByGameSave(accessToken, gameSaveId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isInstanceOf(CollectionModel.class);

        @SuppressWarnings("unchecked")
        CollectionModel<GameSaveTrophyResponse> collectionModel =
                (CollectionModel<GameSaveTrophyResponse>) result.getBody();

        assertNotNull(collectionModel);
        assertThat(collectionModel.getContent())
                .hasSize(1)
                .first()
                .isEqualTo(response);

        verify(tokenProvider).isValid(accessToken);
        verify(provider).findByGameSaveId(gameSaveId);
        verify(assembler).toModel(model);
    }

    @Test
    void findByGameSave_invalidToken_returnsForbidden() {
        // Arrange
        String accessToken = "invalid-token";
        UUID gameSaveId = UUID.randomUUID();

        when(tokenProvider.isValid(accessToken)).thenReturn(false);

        // Act
        ResponseEntity<?> result = controller.findByGameSave(accessToken, gameSaveId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(result.getBody()).isNull();

        verify(tokenProvider).isValid(accessToken);
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByGameSave_nullParameters_returnsNotFound() {
        // Arrange
        String accessToken = "valid-token";
        when(tokenProvider.isValid(accessToken)).thenReturn(true);

        // Act
        ResponseEntity<?> result = controller.findByGameSave(accessToken, null);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(result.getBody()).isInstanceOf(ErrorResponse.class);

        ErrorResponse errorResponse = (ErrorResponse) result.getBody();
        assertNotNull(errorResponse);
        assertThat(errorResponse.error())
                .isEqualTo(ResponseErrorType.GAME_SAVE_TROPHY_GROUP_DOESNT_EXIST.getErrorCode());
        assertThat(errorResponse.message())
                .isEqualTo(ResponseErrorType.GAME_SAVE_TROPHY_GROUP_DOESNT_EXIST.getInfo());

        verify(tokenProvider).isValid(accessToken);
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByGameSave_emptyResults_returnsEmptyCollection() {
        // Arrange
        String accessToken = "valid-token";
        UUID gameSaveId = UUID.randomUUID();

        when(tokenProvider.isValid(accessToken)).thenReturn(true);
        when(provider.findByGameSaveId(gameSaveId)).thenReturn(List.of());

        // Act
        ResponseEntity<?> result = controller.findByGameSave(accessToken, gameSaveId);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isInstanceOf(CollectionModel.class);

        @SuppressWarnings("unchecked")
        CollectionModel<GameSaveTrophyResponse> collectionModel =
                (CollectionModel<GameSaveTrophyResponse>) result.getBody();

        assertNotNull(collectionModel);
        assertThat(collectionModel.getContent()).isEmpty();

        verify(tokenProvider).isValid(accessToken);
        verify(provider).findByGameSaveId(gameSaveId);
        verifyNoInteractions(assembler);
    }
}
