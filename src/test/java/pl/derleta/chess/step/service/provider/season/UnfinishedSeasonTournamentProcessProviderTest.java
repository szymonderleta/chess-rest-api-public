package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UnfinishedSeasonTournamentProcessProviderTest {

    @Test
    void getDataForProcessor_withoutArgs_shouldThrowUnsupportedOperationException() {
        // Arrange
        SeasonTournamentProvider mockProvider = mock(SeasonTournamentProvider.class);
        UnfinishedSeasonTournamentProcessProvider provider = new UnfinishedSeasonTournamentProcessProvider(mockProvider);
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                () -> provider.getDataForProcessor(gameSaveId));

        // Assert
        assertEquals("This method is not supported for this provider", ex.getMessage());
        verifyNoInteractions(mockProvider);
    }

    @Test
    void getDataForProcessor_withSeasonId_shouldReturnUnfinishedItemsFromProvider() {
        // Arrange
        SeasonTournamentProvider mockProvider = mock(SeasonTournamentProvider.class);
        UnfinishedSeasonTournamentProcessProvider provider = new UnfinishedSeasonTournamentProcessProvider(mockProvider);
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        List<SeasonTournament> items = List.of(mock(SeasonTournament.class), mock(SeasonTournament.class));
        when(mockProvider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId)).thenReturn(items);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, seasonId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(items, result.getList());
        verify(mockProvider, times(1)).findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);
    }

    @Test
    void getDataForProcessor_withSeasonId_andProviderReturnsEmpty_shouldReturnEmptyList() {
        // Arrange
        SeasonTournamentProvider mockProvider = mock(SeasonTournamentProvider.class);
        UnfinishedSeasonTournamentProcessProvider provider = new UnfinishedSeasonTournamentProcessProvider(mockProvider);
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        when(mockProvider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId)).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, seasonId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertNotNull(result.getList());
        assertTrue(result.getList().isEmpty());
        verify(mockProvider, times(1)).findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);
    }

    @Test
    void getDataForProcessor_withSeasonId_andProviderReturnsNull_shouldHandleNull() {
        // Arrange
        SeasonTournamentProvider mockProvider = mock(SeasonTournamentProvider.class);
        UnfinishedSeasonTournamentProcessProvider provider = new UnfinishedSeasonTournamentProcessProvider(mockProvider);
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        when(mockProvider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId)).thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, seasonId);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertNull(result.getList());
        verify(mockProvider, times(1)).findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);
    }
}
