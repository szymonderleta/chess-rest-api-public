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
class AwardBlackWinsGamesProcessProviderTest {

    @Mock
    private GameProvider provider;

    @InjectMocks
    private AwardBlackWinsGamesProcessProvider sut;

    @Test
    void getDataForProcessor_withValidGameSave_shouldReturnMergedCandidatesAndPlayerScores() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, gameSavePlayerId);

        Game candidate1 = mock(Game.class);
        Game candidate2 = mock(Game.class);
        List<Game> candidates = List.of(candidate1, candidate2);

        Game playerGame1 = mock(Game.class);
        Game playerGame2 = mock(Game.class);
        List<Game> playerScores = List.of(playerGame1, playerGame2);

        when(provider.findMostBlackWinGamesPlayer(gameSaveId, seasonId))
                .thenReturn(candidates);
        when(provider.findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(playerScores);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(4, result.getList().size());
        Set<Object> actual = new java.util.HashSet<>(result.getList());
        assertTrue(actual.containsAll(candidates));
        assertTrue(actual.containsAll(playerScores));
        verify(provider).findMostBlackWinGamesPlayer(gameSaveId, seasonId);
        verify(provider).findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId);
    }

    @Test
    void getDataForProcessor_withNullCandidates_shouldReturnOnlyPlayerScores() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, gameSavePlayerId);

        Game playerGame = mock(Game.class);
        List<Game> playerScores = List.of(playerGame);

        when(provider.findMostBlackWinGamesPlayer(gameSaveId, seasonId))
                .thenReturn(null);
        when(provider.findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(playerScores);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(1, result.getList().size());
        Set<Object> actual = new java.util.HashSet<>(result.getList());
        assertTrue(actual.containsAll(playerScores));
        verify(provider).findMostBlackWinGamesPlayer(gameSaveId, seasonId);
        verify(provider).findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId);
    }

    @Test
    void getDataForProcessor_withNullPlayerScores_shouldReturnOnlyCandidates() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, gameSavePlayerId);

        Game candidate = mock(Game.class);
        List<Game> candidates = List.of(candidate);

        when(provider.findMostBlackWinGamesPlayer(gameSaveId, seasonId))
                .thenReturn(candidates);
        when(provider.findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(1, result.getList().size());
        Set<Object> actual = new java.util.HashSet<>(result.getList());
        assertTrue(actual.containsAll(candidates));
        verify(provider).findMostBlackWinGamesPlayer(gameSaveId, seasonId);
        verify(provider).findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId);
    }

    @Test
    void getDataForProcessor_withBothNull_shouldReturnEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, gameSavePlayerId);

        when(provider.findMostBlackWinGamesPlayer(gameSaveId, seasonId))
                .thenReturn(null);
        when(provider.findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider).findMostBlackWinGamesPlayer(gameSaveId, seasonId);
        verify(provider).findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId);
    }

    @Test
    void getDataForProcessor_withEmptyLists_shouldReturnEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, gameSavePlayerId);

        when(provider.findMostBlackWinGamesPlayer(gameSaveId, seasonId))
                .thenReturn(List.of());
        when(provider.findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider).findMostBlackWinGamesPlayer(gameSaveId, seasonId);
        verify(provider).findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId);
    }

    @Test
    void getDataForProcessor_withNoArgs_shouldThrowException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThrows(Exception.class, () -> sut.getDataForProcessor(gameSaveId));
    }

    @Test
    void getDataForProcessor_withInvalidArgsType_shouldThrowException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        String invalidArg = "not a GameSave";

        // Act & Assert
        assertThrows(Exception.class, () -> sut.getDataForProcessor(gameSaveId, invalidArg));
    }

    @Test
    void getDataForProcessor_withNoArgs_shouldThrowUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThrows(UnsupportedOperationException.class,
                () -> sut.getDataForProcessor(gameSaveId));
    }

    @Test
    void getDataForProcessor_withInvalidArgsType_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        String invalidArg = "not a GameSave";

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, invalidArg));
    }

    @Test
    void getDataForProcessor_withMultipleArgs_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSave gameSave1 = mock(GameSave.class);
        GameSave gameSave2 = mock(GameSave.class);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, gameSave1, gameSave2));
        verifyNoInteractions(provider);
    }


    @Test
    void getDataForProcessor_withoutArgs_shouldThrowUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThrows(UnsupportedOperationException.class,
                () -> sut.getDataForProcessor(gameSaveId));
    }

    private GameSave createMockGameSave(UUID seasonId, UUID gameSavePlayerId) {
        GameSave gameSave = mock(GameSave.class);

        when(gameSave.seasonId()).thenReturn(seasonId);
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        return gameSave;
    }

}
