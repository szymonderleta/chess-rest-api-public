package pl.derleta.chess.step.service.provider.template;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.service.temp.TempTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TempTournamentPhaseProcessProviderTest {

    @Test
    void getDataForProcessor_whenProviderReturnsMultipleItems_shouldReturnDataAsList() {
        // Arrange
        TempTournamentPhaseProvider mockProvider = mock(TempTournamentPhaseProvider.class);
        UUID gameSaveId = UUID.randomUUID();
        List<TempTournamentPhase> mockDataList = List.of(mock(TempTournamentPhase.class), mock(TempTournamentPhase.class));
        when(mockProvider.getAll()).thenReturn(mockDataList);
        TempTournamentPhaseProcessProvider provider = new TempTournamentPhaseProcessProvider(mockProvider);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(mockDataList, result.getList());
        verify(mockProvider, times(1)).getAll();
    }

    @Test
    void getDataForProcessor_whenProviderReturnsNoItems_shouldReturnEmptyList() {
        // Arrange
        TempTournamentPhaseProvider mockProvider = mock(TempTournamentPhaseProvider.class);
        UUID gameSaveId = UUID.randomUUID();
        when(mockProvider.getAll()).thenReturn(List.of());
        TempTournamentPhaseProcessProvider provider = new TempTournamentPhaseProcessProvider(mockProvider);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertNotNull(result.getList());
        assertTrue(result.getList().isEmpty());
        verify(mockProvider, times(1)).getAll();
    }

    @Test
    void getDataForProcessor_whenProviderReturnsNull_shouldHandleNullValues() {
        // Arrange
        TempTournamentPhaseProvider mockProvider = mock(TempTournamentPhaseProvider.class);
        UUID gameSaveId = UUID.randomUUID();
        when(mockProvider.getAll()).thenReturn(null);
        TempTournamentPhaseProcessProvider provider = new TempTournamentPhaseProcessProvider(mockProvider);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());  // Updated: If list is null, isList() should return false
        assertNull(result.getList());
        verify(mockProvider, times(1)).getAll();
    }

}
