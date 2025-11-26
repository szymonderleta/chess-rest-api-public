package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.GameSaveSeasonAssembler;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveSeasonResponse;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSaveSeasonControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private GameSaveSeasonProvider provider;

    @Mock
    private GameSaveSeasonAssembler assembler;

    @InjectMocks
    private GameSaveSeasonController controller;

    @Test
    void findLastTenByGameSaveId_whenTokenInvalid_returnsForbidden() {
        // Arrange
        String accessToken = "invalid-token";
        UUID gameSaveId = UUID.randomUUID();

        when(tokenProvider.isValid(accessToken)).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.findLastTenByGameSaveId(accessToken, gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNull();

        verify(tokenProvider).isValid(accessToken);
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findLastTenByGameSaveId_whenTokenValidAndNoData_returnsEmptyList() {
        // Arrange
        String accessToken = "valid-token";
        UUID gameSaveId = UUID.randomUUID();

        when(tokenProvider.isValid(accessToken)).thenReturn(true);
        when(provider.findLastTenByGameSaveId(gameSaveId)).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<?> response = controller.findLastTenByGameSaveId(accessToken, gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(CollectionModel.class);

        CollectionModel<?> collectionModel = (CollectionModel<?>) response.getBody();
        assertThat(collectionModel).isNotNull();
        assertThat(collectionModel.getContent()).isEmpty();

        verify(tokenProvider).isValid(accessToken);
        verify(provider).findLastTenByGameSaveId(gameSaveId);
        verifyNoMoreInteractions(assembler);
    }

    @Test
    void findLastTenByGameSaveId_whenTokenValidAndDataExists_returnsData() {
        // Arrange
        String accessToken = "valid-token";
        UUID gameSaveId = UUID.randomUUID();
        GameSaveSeason season = mock(GameSaveSeason.class);
        GameSaveSeasonResponse seasonResponse = mock(GameSaveSeasonResponse.class);
        List<GameSaveSeason> seasons = List.of(season);

        when(tokenProvider.isValid(accessToken)).thenReturn(true);
        when(provider.findLastTenByGameSaveId(gameSaveId)).thenReturn(seasons);
        when(assembler.toModel(season)).thenReturn(seasonResponse);

        // Act
        ResponseEntity<?> response = controller.findLastTenByGameSaveId(accessToken, gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(CollectionModel.class);

        CollectionModel<?> collectionModel = (CollectionModel<?>) response.getBody();
        assertThat(collectionModel).isNotNull();
        assertThat(collectionModel.getContent()).hasSize(1);

        verify(tokenProvider).isValid(accessToken);
        verify(provider).findLastTenByGameSaveId(gameSaveId);
        verify(assembler).toModel(season);
    }

    @Test
    void findLastTenByGameSaveId_whenTokenValidAndMultipleSeasons_returnsAllSeasons() {
        // Arrange
        String accessToken = "valid-token";
        UUID gameSaveId = UUID.randomUUID();

        GameSaveSeason season1 = mock(GameSaveSeason.class);
        GameSaveSeason season2 = mock(GameSaveSeason.class);
        GameSaveSeasonResponse response1 = mock(GameSaveSeasonResponse.class);
        GameSaveSeasonResponse response2 = mock(GameSaveSeasonResponse.class);
        List<GameSaveSeason> seasons = List.of(season1, season2);

        when(tokenProvider.isValid(accessToken)).thenReturn(true);
        when(provider.findLastTenByGameSaveId(gameSaveId)).thenReturn(seasons);
        when(assembler.toModel(season1)).thenReturn(response1);
        when(assembler.toModel(season2)).thenReturn(response2);

        // Act
        ResponseEntity<?> response = controller.findLastTenByGameSaveId(accessToken, gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(CollectionModel.class);

        CollectionModel<?> collectionModel = (CollectionModel<?>) response.getBody();
        assertThat(collectionModel).isNotNull();
        assertThat(collectionModel.getContent()).hasSize(2);

        verify(tokenProvider).isValid(accessToken);
        verify(provider).findLastTenByGameSaveId(gameSaveId);
        verify(assembler).toModel(season1);
        verify(assembler).toModel(season2);
    }

}