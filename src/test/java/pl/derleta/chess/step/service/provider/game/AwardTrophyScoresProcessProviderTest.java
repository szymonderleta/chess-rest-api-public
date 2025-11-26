package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.service.game.save.GameSaveMedalProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AwardTrophyScoresProcessProviderTest {

    @Mock
    private GameSaveMedalProvider provider;

    @InjectMocks
    private AwardTrophyScoresProcessProvider sut;

    private UUID gameSaveId;
    private UUID seasonId;
    private GameSave gameSave;

    @BeforeEach
    void setUp() {
        gameSaveId = UUID.randomUUID();
        seasonId = UUID.randomUUID();
        gameSave = mock(GameSave.class);

    }

    @Test
    void getDataForProcessor_withoutArgs_shouldThrowUnsupportedOperationException() {
        // Act
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                () -> sut.getDataForProcessor(gameSaveId));

        // Assert
        assertTrue(ex.getMessage().contains("not supported"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withValidGameSave_shouldReturnCandidatesWrappedInStepDataResult() {
        // Arrange
        when(gameSave.seasonId()).thenReturn(seasonId);
        List<GameSaveMedal> candidates = List.of(mock(GameSaveMedal.class), mock(GameSaveMedal.class));
        when(provider.getAchievementCandidates(gameSaveId, seasonId)).thenReturn(candidates);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(candidates, result.getList());
        verify(provider).getAchievementCandidates(gameSaveId, seasonId);
    }

    @Test
    void getDataForProcessor_withEmptyCandidatesList_shouldReturnEmptyStepDataResult() {
        // Arrange
        when(gameSave.seasonId()).thenReturn(seasonId);

        List<GameSaveMedal> emptyCandidates = List.of();
        when(provider.getAchievementCandidates(gameSaveId, seasonId)).thenReturn(emptyCandidates);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider).getAchievementCandidates(gameSaveId, seasonId);
    }

    @Test
    void getDataForProcessor_withCandidatesAndPlayerScore_shouldReturnMergedList() {
        // Arrange
        when(gameSave.seasonId()).thenReturn(seasonId);

        int year = 2025;
        UUID playerId = UUID.randomUUID();
        when(gameSave.currentGameYear()).thenReturn(year);
        when(gameSave.gameSavePlayerId()).thenReturn(playerId);

        List<GameSaveMedal> candidates = List.of(mock(GameSaveMedal.class));
        List<GameSaveMedal> playerScore = List.of(mock(GameSaveMedal.class), mock(GameSaveMedal.class));

        when(provider.getAchievementCandidates(gameSaveId, seasonId)).thenReturn(candidates);
        when(provider.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year)).thenReturn(playerScore);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        List<ModelData> expected = new ArrayList<>();
        expected.addAll(candidates);
        expected.addAll(playerScore);

        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(expected, result.getList());
        verify(provider).getAchievementCandidates(gameSaveId, seasonId);
        verify(provider).findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year);
    }

    @Test
    void getDataForProcessor_withNullArgs_shouldThrowIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, (Object[]) null));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withInvalidArgType_shouldThrowIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, "invalidArg"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withMultipleArgs_shouldThrowIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, gameSave, "extraArg"));
        verifyNoInteractions(provider);
    }

}
