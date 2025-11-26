package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.service.game.save.GameSaveAchievementCounterProvider;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveAchievementCounterProcessProviderTest {

    @Mock
    private GameSaveAchievementCounterProvider provider;

    @InjectMocks
    private GameSaveAchievementCounterProcessProvider sut;

    @Test
    void getDataForProcessor_whenListNotEmpty_shouldReturnWrappedList() {
        // Arrange
        UUID id = UUID.randomUUID();
        GameSaveAchievementCounter c1 = new GameSaveAchievementCounter(1, id, 10.0, null, null);
        List<GameSaveAchievementCounter> list = List.of(c1);
        when(provider.findByGameSaveId(id)).thenReturn(list);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(id);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertSame(list, result.getList());
        verify(provider, times(1)).findByGameSaveId(id);
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_whenListIsNull_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(provider.findByGameSaveId(id)).thenReturn(null);

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(id));

        // Assert
        assertTrue(ex.getMessage().contains(id.toString()));
    }

    @Test
    void getDataForProcessor_whenListIsEmpty_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(provider.findByGameSaveId(id)).thenReturn(List.of());

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(id));

        // Assert
        assertTrue(ex.getMessage().contains(id.toString()));
    }
}
