package pl.derleta.chess.step.service.provider.template;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.service.temp.TempCalendarEventProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TempCalendarEventProcessProviderTest {

    @Test
    void getDataForProcessor_whenProviderReturnsMultipleItems_shouldReturnDataAsList() {
        // Arrange
        TempCalendarEventProvider mockProvider = mock(TempCalendarEventProvider.class);
        UUID gameSaveId = UUID.randomUUID();
        List<TempCalendarEvent> mockDataList = List.of(mock(TempCalendarEvent.class), mock(TempCalendarEvent.class));
        when(mockProvider.getAll()).thenReturn(mockDataList);
        TempCalendarEventProcessProvider provider = new TempCalendarEventProcessProvider(mockProvider);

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
        TempCalendarEventProvider mockProvider = mock(TempCalendarEventProvider.class);
        UUID gameSaveId = UUID.randomUUID();
        when(mockProvider.getAll()).thenReturn(List.of());
        TempCalendarEventProcessProvider provider = new TempCalendarEventProcessProvider(mockProvider);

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
        TempCalendarEventProvider mockProvider = mock(TempCalendarEventProvider.class);
        UUID gameSaveId = UUID.randomUUID();
        when(mockProvider.getAll()).thenReturn(null);
        TempCalendarEventProcessProvider provider = new TempCalendarEventProcessProvider(mockProvider);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertNull(result.getList());
        verify(mockProvider, times(1)).getAll();
    }

}
