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
class AwardCheckmateWinsGamesProcessProviderTest {

    @Mock
    private GameProvider provider;

    @InjectMocks
    private AwardCheckmateWinsGamesProcessProvider sut;

    @Test
    void getDataForProcessor_withoutArgs_shouldThrowUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                () -> sut.getDataForProcessor(gameSaveId));

        assertTrue(ex.getMessage().contains("not supported"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withValidGameSave_shouldReturnMergedGamesListWithCandidatesAndPlayerScore() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, playerId);
        Game candidate1 = mock(Game.class);
        Game candidate2 = mock(Game.class);
        Game playerGame1 = mock(Game.class);
        Game playerGame2 = mock(Game.class);
        List<Game> candidates = List.of(candidate1, candidate2);
        List<Game> playerScore = List.of(playerGame1, playerGame2);

        when(provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId))
                .thenReturn(candidates);
        when(provider.findAllPlayerCheckmateWinGames(gameSaveId, seasonId, playerId))
                .thenReturn(playerScore);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(4, result.getList().size());
        Set<Object> actual = new java.util.HashSet<>(result.getList());
        assertTrue(actual.containsAll(candidates));
        assertTrue(actual.containsAll(playerScore));
        verify(provider).findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);
        verify(provider).findAllPlayerCheckmateWinGames(gameSaveId, seasonId, playerId);
    }

    @Test
    void getDataForProcessor_withNullCandidates_shouldReturnOnlyPlayerScore() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, playerId);
        Game playerGame = mock(Game.class);
        List<Game> playerScore = List.of(playerGame);

        when(provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId))
                .thenReturn(null);
        when(provider.findAllPlayerCheckmateWinGames(gameSaveId, seasonId, playerId))
                .thenReturn(playerScore);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(1, result.getList().size());
        Set<Object> actual = new java.util.HashSet<>(result.getList());
        assertTrue(actual.containsAll(playerScore));
        verify(provider).findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);
        verify(provider).findAllPlayerCheckmateWinGames(gameSaveId, seasonId, playerId);
    }

    @Test
    void getDataForProcessor_withNullPlayerScore_shouldReturnOnlyCandidates() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, playerId);
        Game candidate = mock(Game.class);
        List<Game> candidates = List.of(candidate);

        when(provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId))
                .thenReturn(candidates);
        when(provider.findAllPlayerCheckmateWinGames(gameSaveId, seasonId, playerId))
                .thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(1, result.getList().size());
        Set<Object> actual = new java.util.HashSet<>(result.getList());
        assertTrue(actual.containsAll(candidates));
        verify(provider).findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);
        verify(provider).findAllPlayerCheckmateWinGames(gameSaveId, seasonId, playerId);
    }

    @Test
    void getDataForProcessor_withBothNull_shouldReturnEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, playerId);

        when(provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId))
                .thenReturn(null);
        when(provider.findAllPlayerCheckmateWinGames(gameSaveId, seasonId, playerId))
                .thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider).findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);
        verify(provider).findAllPlayerCheckmateWinGames(gameSaveId, seasonId, playerId);
    }

    @Test
    void getDataForProcessor_withEmptyLists_shouldReturnEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId, playerId);

        when(provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId))
                .thenReturn(List.of());
        when(provider.findAllPlayerCheckmateWinGames(gameSaveId, seasonId, playerId))
                .thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider).findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);
        verify(provider).findAllPlayerCheckmateWinGames(gameSaveId, seasonId, playerId);
    }

    @Test
    void getDataForProcessor_withNullArgs_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, (Object[]) null));

        assertTrue(ex.getMessage().toLowerCase().contains("gamesave"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withInvalidArgumentType_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        String invalidArg = "notAGameSave";

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, invalidArg));

        assertTrue(ex.getMessage().toLowerCase().contains("gamesave"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withEmptyArgs_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, new Object[]{}));

        assertTrue(ex.getMessage().toLowerCase().contains("gamesave"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withMultipleGameSaveArgs_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSave gameSave1 = mock(GameSave.class);
        GameSave gameSave2 = mock(GameSave.class);

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, gameSave1, gameSave2));

        assertTrue(ex.getMessage().contains("Exactly one argument of type GameSave is required"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withGameSaveAndOtherArgs_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSave gameSave = mock(GameSave.class);
        String otherArg = "otherArgument";

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, gameSave, otherArg));

        assertTrue(ex.getMessage().contains("Exactly one argument of type GameSave is required"));
        verifyNoInteractions(provider);
    }

    private GameSave createMockGameSave(UUID seasonId, UUID playerId) {
        GameSave gameSave = mock(GameSave.class);

        when(gameSave.seasonId()).thenReturn(seasonId);
        when(gameSave.gameSavePlayerId()).thenReturn(playerId);

        return gameSave;
    }

}
