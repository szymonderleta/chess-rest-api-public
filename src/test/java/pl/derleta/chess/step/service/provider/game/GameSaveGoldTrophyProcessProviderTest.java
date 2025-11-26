package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.service.game.save.GameSaveTrophyProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveGoldTrophyProcessProviderTest {

    @Mock
    private GameSaveTrophyProvider provider;

    @InjectMocks
    private GameSaveGoldTrophyProcessProvider sut;

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_validGameSaveId_shouldReturnStepDataResultWithModelData() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        List<GameSaveTrophy> mockData = mock(List.class);
        when(provider.findUniqueByGameSaveId(gameSaveId)).thenReturn(mockData);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertSame(mockData, result.getList());
        verify(provider, times(1)).findUniqueByGameSaveId(gameSaveId);
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_validGameSaveId_providerReturnsNull_shouldReturnStepDataResultWithNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(provider.findUniqueByGameSaveId(gameSaveId)).thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertNull(result.getList());
        verify(provider, times(1)).findUniqueByGameSaveId(gameSaveId);
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_nullGameSaveId_shouldReturnStepDataResultWithNull() {
        // Arrange
        when(provider.findUniqueByGameSaveId(null)).thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(null);

        // Assert
        assertNotNull(result);
        assertNull(result.getList());
        verify(provider, times(1)).findUniqueByGameSaveId(null);
        verifyNoMoreInteractions(provider);
    }

}
