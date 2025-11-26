package pl.derleta.chess.step.process.season.create;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementCounterProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementCounterProcessUpdater;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class ResetSeasonAchievementCountersProcessorTest {

    private final GameSaveAchievementCounterProcessUpdater updater = mock(GameSaveAchievementCounterProcessUpdater.class);
    private final GameSaveAchievementCounterMapper mapper = mock(GameSaveAchievementCounterMapper.class);

    private final ResetSeasonAchievementCountersProcessor processor = new ResetSeasonAchievementCountersProcessor(updater, mapper);

    @Test
    void processList_existingCounter_resetsAndMaps() {
        // Arrange
        UUID gsId = UUID.randomUUID();
        int achievementId = GameSaveAchievementUtil.SEASON_ACHIEVEMENT_COUNTERS[0];
        GameSaveAchievementCounter existing = new GameSaveAchievementCounter(
                achievementId, gsId, 7.0,
                new Timestamp(System.currentTimeMillis()-10000), new Timestamp(System.currentTimeMillis()-5000)
        );
        GameSaveAchievementCounterEntity mapped = new GameSaveAchievementCounterEntity();
        when(mapper.toEntity(any(GameSaveAchievementCounter.class))).thenReturn(mapped);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveAchievementCounterProcessProvider.class, List.of(existing)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<GameSaveAchievementCounterEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());
        ArgumentCaptor<GameSaveAchievementCounter> captor = ArgumentCaptor.forClass(GameSaveAchievementCounter.class);
        verify(mapper, times(1)).toEntity(captor.capture());
        GameSaveAchievementCounter passed = captor.getValue();
        assertEquals(achievementId, passed.achievementId());
        assertEquals(gsId, passed.gameSaveId());
        assertEquals(0.0, passed.value());
    }

    @Test
    void processList_missingCounter_createsNewAndMaps() {
        // Arrange
        UUID gsId = UUID.randomUUID();
        int otherId = 999; // different from season counter id
        GameSaveAchievementCounter other = new GameSaveAchievementCounter(
                otherId, gsId, 2.0,
                new Timestamp(System.currentTimeMillis()-10000), new Timestamp(System.currentTimeMillis()-5000)
        );
        GameSaveAchievementCounterEntity mapped = new GameSaveAchievementCounterEntity();
        when(mapper.toEntity(any(GameSaveAchievementCounter.class))).thenReturn(mapped);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveAchievementCounterProcessProvider.class, List.of(other)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<GameSaveAchievementCounterEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertEquals(GameSaveAchievementUtil.SEASON_ACHIEVEMENT_COUNTERS.length, result.size());
        verify(mapper, times(GameSaveAchievementUtil.SEASON_ACHIEVEMENT_COUNTERS.length)).toEntity(any());
        // ensure created with target id
        ArgumentCaptor<GameSaveAchievementCounter> captor = ArgumentCaptor.forClass(GameSaveAchievementCounter.class);
        verify(mapper, atLeastOnce()).toEntity(captor.capture());
        boolean containsSeasonId = captor.getAllValues().stream()
                .anyMatch(c -> c.achievementId().equals(GameSaveAchievementUtil.SEASON_ACHIEVEMENT_COUNTERS[0]));
        assertTrue(containsSeasonId);
    }

    @Test
    void processList_emptyList_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveAchievementCounterProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }
}
