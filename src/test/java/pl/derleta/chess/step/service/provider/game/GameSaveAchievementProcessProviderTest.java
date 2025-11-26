package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.reference.achievement.Achievement;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.service.game.save.GameSaveAchievementProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveAchievementProcessProviderTest {

    @Mock
    private GameSaveAchievementProvider achievementProvider;

    @InjectMocks
    private GameSaveAchievementProcessProvider sut;

    @Test
    void getDataForProcessor_whenListNotEmpty_shouldReturnWrappedList() {
        // Arrange
        UUID id = UUID.randomUUID();
        AchievementType type = new AchievementType(1, "type", "desc");
        Achievement ach = new Achievement(1, "a", "d", type, null, true, Set.of());
        GameSaveAchievement item = new GameSaveAchievement(id, ach, 1.0, 1, 0.0, null, null);
        List<GameSaveAchievement> list = List.of(item);
        when(achievementProvider.findByGameSaveId(id)).thenReturn(list);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(id);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertSame(list, result.getList());
        verify(achievementProvider, times(1)).findByGameSaveId(id);
        verifyNoMoreInteractions(achievementProvider);
    }

    @Test
    void getDataForProcessor_whenListIsNull_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(achievementProvider.findByGameSaveId(id)).thenReturn(null);

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(id));

        // Assert
        assertTrue(ex.getMessage().contains(id.toString()));
    }

    @Test
    void getDataForProcessor_whenListIsEmpty_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(achievementProvider.findByGameSaveId(id)).thenReturn(List.of());

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(id));

        // Assert
        assertTrue(ex.getMessage().contains(id.toString()));
    }

}
