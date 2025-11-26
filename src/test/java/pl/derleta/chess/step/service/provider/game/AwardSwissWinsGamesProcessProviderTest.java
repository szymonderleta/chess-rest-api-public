package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AwardSwissWinsGamesProcessProviderTest {

    @Mock
    private GameProvider provider;

    @InjectMocks
    private AwardSwissWinsGamesProcessProvider sut;

    @Test
    void getDataForProcessor_withValidGameSave_shouldReturnMergedGamesList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, gameSavePlayerId);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        Game game3 = mock(Game.class);
        List<Game> candidatesGames = List.of(game1, game2);
        List<Game> playerScoreGames = List.of(game3);

        when(provider.findMostSwissWinPlayersGames(gameSaveId, seasonId)).thenReturn(candidatesGames);
        when(provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId)).thenReturn(playerScoreGames);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(3, result.getList().size());
        Set<Object> actual = new java.util.HashSet<>(result.getList());
        assertTrue(actual.containsAll(candidatesGames));
        assertTrue(actual.containsAll(playerScoreGames));
        verify(provider).findMostSwissWinPlayersGames(gameSaveId, seasonId);
        verify(provider).findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId);
    }

    @Test
    void getDataForProcessor_withNullCandidates_shouldReturnOnlyPlayerScoreGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, gameSavePlayerId);
        Game game1 = mock(Game.class);
        List<Game> playerScoreGames = List.of(game1);

        when(provider.findMostSwissWinPlayersGames(gameSaveId, seasonId)).thenReturn(null);
        when(provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId)).thenReturn(playerScoreGames);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(1, result.getList().size());
        Set<Object> actual = new java.util.HashSet<>(result.getList());
        assertTrue(actual.containsAll(playerScoreGames));
        verify(provider).findMostSwissWinPlayersGames(gameSaveId, seasonId);
        verify(provider).findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId);
    }

    @Test
    void getDataForProcessor_withNullPlayerScore_shouldReturnOnlyCandidatesGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, gameSavePlayerId);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        List<Game> candidatesGames = List.of(game1, game2);

        when(provider.findMostSwissWinPlayersGames(gameSaveId, seasonId)).thenReturn(candidatesGames);
        when(provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId)).thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(2, result.getList().size());
        Set<Object> actual = new java.util.HashSet<>(result.getList());
        assertTrue(actual.containsAll(candidatesGames));
        verify(provider).findMostSwissWinPlayersGames(gameSaveId, seasonId);
        verify(provider).findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId);
    }

    @Test
    void getDataForProcessor_withBothNull_shouldReturnEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, gameSavePlayerId);

        when(provider.findMostSwissWinPlayersGames(gameSaveId, seasonId)).thenReturn(null);
        when(provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId)).thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider).findMostSwissWinPlayersGames(gameSaveId, seasonId);
        verify(provider).findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId);
    }

    @Test
    void getDataForProcessor_withEmptyLists_shouldReturnEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, gameSavePlayerId);
        List<Game> emptyCandidates = List.of();
        List<Game> emptyPlayerScore = List.of();

        when(provider.findMostSwissWinPlayersGames(gameSaveId, seasonId)).thenReturn(emptyCandidates);
        when(provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId)).thenReturn(emptyPlayerScore);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider).findMostSwissWinPlayersGames(gameSaveId, seasonId);
        verify(provider).findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId);
    }

    @Test
    void getDataForProcessor_withoutArgs_shouldThrowUnsupportedOperationException() {
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> sut.getDataForProcessor(UUID.randomUUID()));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withNullArgs_shouldThrowIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(UUID.randomUUID(), (Object[]) null));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withInvalidArgumentType_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        String invalidArg = "notAGameSave";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(gameSaveId, invalidArg));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withEmptyArgs_shouldThrowIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(UUID.randomUUID(), new Object[]{}));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withMultipleGameSaveArgs_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSave gameSave1 = mock(GameSave.class);
        GameSave gameSave2 = mock(GameSave.class);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(gameSaveId, gameSave1, gameSave2));
        verifyNoInteractions(provider);
    }

    private GameSave createMockGameSave(UUID seasonId, UUID gameSavePlayerId) {
        GameSave gameSave = mock(GameSave.class);

        when(gameSave.seasonId()).thenReturn(seasonId);
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        return gameSave;
    }

}
