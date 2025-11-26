package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ChessTitleCandidatesFromSeasonRankingProcessProviderTest {

    @Mock
    private GameSaveRankingSeasonProvider provider;

    @InjectMocks
    private ChessTitleCandidatesFromSeasonRankingProcessProvider sut;

    @Test
    void getDataForProcessor_withArgs_validRankingId_shouldReturnTopPlayersWrappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 5;
        GameSaveRankingSeason r1 = mock(GameSaveRankingSeason.class);
        GameSaveRankingSeason r2 = mock(GameSaveRankingSeason.class);
        List<GameSaveRankingSeason> top = List.of(r1, r2);
        when(provider.findTopPlayers(eq(gameSaveId), eq(rankingId), anyInt())).thenReturn(top);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(gameSaveId, rankingId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertSame(top, result.getList());
        verify(provider, times(1)).findTopPlayers(eq(gameSaveId), eq(rankingId), anyInt());
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_withoutArgs_shouldThrowUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> sut.getDataForProcessor(gameSaveId));

        // Assert
        assertTrue(ex.getMessage().contains("not supported"));
    }

    @Test
    void getDataForProcessor_withArgs_nullArgs_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(gameSaveId, (Object[]) null));

        // Assert
        assertTrue(ex.getMessage().toLowerCase().contains("integer"));
    }

    @Test
    void getDataForProcessor_withArgs_invalidType_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(gameSaveId, "notAnInteger"));

        // Assert
        assertTrue(ex.getMessage().toLowerCase().contains("integer"));
    }
}
