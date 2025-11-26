package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.service.game.save.GameSaveRankingGlobalProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveRankingGlobalProcessProviderTest {

    @Mock
    private GameSaveRankingGlobalProvider provider;

    @InjectMocks
    private GameSaveRankingGlobalProcessProvider sut;

    @Test
    void getDataForProcessor_validGameSaveId_returnsStepDataResultWithList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveRankingGlobal g1 = mock(GameSaveRankingGlobal.class);
        GameSaveRankingGlobal g2 = mock(GameSaveRankingGlobal.class);
        List<GameSaveRankingGlobal> data = List.of(g1, g2);
        when(provider.findAllByGameSaveId(gameSaveId)).thenReturn(data);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertSame(data, result.getList());
        verify(provider, times(1)).findAllByGameSaveId(gameSaveId);
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_validGameSaveId_noData_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(provider.findAllByGameSaveId(gameSaveId)).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider, times(1)).findAllByGameSaveId(gameSaveId);
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_nullGameSaveId_throwsException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> sut.getDataForProcessor(null));
        verifyNoInteractions(provider);
    }
}
