package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class EventPlayerGamesProcessProviderTest {

    @Mock
    private GameProvider provider;

    @InjectMocks
    private EventPlayerGamesProcessProvider sut;

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_withValidGameSave_returnsGamesList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSave gameSave = createMockGameSave(playerId, date);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        List<Game> games = List.of(game1, game2);

        when(provider.findEventGamesForPlayer(gameSaveId, playerId, date))
                .thenReturn(games);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).hasSize(2);
        assertThat((List<Game>)result.getList()).containsExactly(game1, game2);
        verify(provider).findEventGamesForPlayer(gameSaveId, playerId, date);
    }

    @Test
    void getDataForProcessor_withEmptyGamesList_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSave gameSave = createMockGameSave(playerId, date);

        when(provider.findEventGamesForPlayer(gameSaveId, playerId, date))
                .thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).isEmpty();
        verify(provider).findEventGamesForPlayer(gameSaveId, playerId, date);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_withSingleGame_returnsSingleGameList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSave gameSave = createMockGameSave(playerId, date);
        Game game = mock(Game.class);

        when(provider.findEventGamesForPlayer(gameSaveId, playerId, date))
                .thenReturn(List.of(game));

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).hasSize(1);
        assertThat((List<Game>)result.getList()).containsExactly(game);
        verify(provider).findEventGamesForPlayer(gameSaveId, playerId, date);
    }

    @Test
    void getDataForProcessor_withNoArgs_throwsUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withInvalidArgsType_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        String invalidArg = "not a GameSave";

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, invalidArg))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withNullArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, (Object[]) null))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withMultipleArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSave gameSave1 = mock(GameSave.class);
        GameSave gameSave2 = mock(GameSave.class);

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, gameSave1, gameSave2))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(provider);
    }

@Test
void getDataForProcessor_withNullGameSaveStep_throwsNullPointerException() {
    // Arrange
    UUID gameSaveId = UUID.randomUUID();
    GameSave gameSave = mock(GameSave.class);

    when(gameSave.gameSaveStep()).thenReturn(null);

    // Act & Assert
    assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, gameSave))
            .isInstanceOf(NullPointerException.class);
    verifyNoInteractions(provider);
}

@Test
void getDataForProcessor_withNullGameSave_throwsIllegalArgumentException() {
    // Arrange
    UUID gameSaveId = UUID.randomUUID();
    Object[] args = new Object[]{null};

    // Act & Assert
    assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, args))
            .isInstanceOf(IllegalArgumentException.class);
    verifyNoInteractions(provider);
}

    @Test
    void getDataForProcessor_withNullPlayerId_callsProviderWithNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSave gameSave = createMockGameSave(null, date);

        when(provider.findEventGamesForPlayer(gameSaveId, null, date))
                .thenThrow(new IllegalArgumentException());

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, gameSave))
                .isInstanceOf(IllegalArgumentException.class);
        verify(provider).findEventGamesForPlayer(gameSaveId, null, date);
    }

    @Test
    void getDataForProcessor_withNullDate_callsProviderWithNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(playerId, null);

        when(provider.findEventGamesForPlayer(gameSaveId, playerId, null))
                .thenThrow(new IllegalArgumentException());

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, gameSave))
                .isInstanceOf(IllegalArgumentException.class);
        verify(provider).findEventGamesForPlayer(gameSaveId, playerId, null);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_withMultipleGames_returnsAllGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSave gameSave = createMockGameSave(playerId, date);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        Game game3 = mock(Game.class);
        List<Game> games = List.of(game1, game2, game3);

        when(provider.findEventGamesForPlayer(gameSaveId, playerId, date))
                .thenReturn(games);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).hasSize(3);
        assertThat((List<Game>)result.getList()).containsExactly(game1, game2, game3);
        verify(provider).findEventGamesForPlayer(gameSaveId, playerId, date);
    }

    private GameSave createMockGameSave(UUID playerId, Date date) {
        GameSave gameSave = mock(GameSave.class);
        GameSaveStep gameSaveStep = mock(GameSaveStep.class);

        when(gameSave.gameSaveStep()).thenReturn(gameSaveStep);
        when(gameSaveStep.date()).thenReturn(date);
        when(gameSave.gameSavePlayerId()).thenReturn(playerId);

        return gameSave;
    }

}
