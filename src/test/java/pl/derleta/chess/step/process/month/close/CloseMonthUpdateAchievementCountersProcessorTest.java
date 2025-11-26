package pl.derleta.chess.step.process.month.close;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementCounterProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementCounterProcessUpdater;
import pl.derleta.chess.util.AchievementCountersUtils;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


class CloseMonthUpdateAchievementCountersProcessorTest {

    private final GameSaveAchievementCounterMapper mapper = mock(GameSaveAchievementCounterMapper.class);
    private final GameSaveAchievementCounterProcessUpdater updater = mock(GameSaveAchievementCounterProcessUpdater.class);

    private CloseMonthUpdateAchievementCountersProcessor newProcessor() {
        return new CloseMonthUpdateAchievementCountersProcessor(updater, mapper);
    }

    @Test
    void processList_validInputs_mapsUpdatedCounters() {
        // Arrange
        CloseMonthUpdateAchievementCountersProcessor processor = newProcessor();

        GameSave gameSave = new GameSave(
                UUID.randomUUID(),
                "GS",
                UUID.randomUUID(),
                123L,
                null,
                new java.sql.Date(System.currentTimeMillis()),
                2025,
                10,
                null,
                0.0f,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );

        GameSaveAchievementCounter c1 = new GameSaveAchievementCounter(87, gameSave.id(), 1.0, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));
        GameSaveAchievementCounter c2 = new GameSaveAchievementCounter(88, gameSave.id(), 2.0, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));
        List<GameSaveAchievementCounter> countersIn = List.of(c1, c2);

        GameSaveRankingSeason r1 = mock(GameSaveRankingSeason.class);
        List<GameSaveRankingSeason> seasonRanking = List.of(r1);

        GameSaveAchievementCounter updated1 = new GameSaveAchievementCounter(87, gameSave.id(), 3.0, c1.createdAt(), c1.updatedAt());
        GameSaveAchievementCounter updated2 = new GameSaveAchievementCounter(88, gameSave.id(), 4.0, c2.createdAt(), c2.updatedAt());
        List<GameSaveAchievementCounter> updatedCounters = List.of(updated1, updated2);

        GameSaveAchievementCounterEntity e1 = mock(GameSaveAchievementCounterEntity.class);
        GameSaveAchievementCounterEntity e2 = mock(GameSaveAchievementCounterEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveAchievementCounterProcessProvider.class, countersIn,
                GameSaveProcessProvider.class, gameSave
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CloseMonthUpdateRankingSeasonProcessor.class, seasonRanking
        );

        try (MockedStatic<AchievementCountersUtils> utils = Mockito.mockStatic(AchievementCountersUtils.class)) {
            utils.when(() -> AchievementCountersUtils.updateMonthCounters(countersIn, gameSave, seasonRanking))
                    .thenReturn(updatedCounters);
            when(mapper.toEntity(updated1)).thenReturn(e1);
            when(mapper.toEntity(updated2)).thenReturn(e2);

            // Act
            List<GameSaveAchievementCounterEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
            assertSame(e1, result.get(0));
            assertSame(e2, result.get(1));
            utils.verify(() -> AchievementCountersUtils.updateMonthCounters(countersIn, gameSave, seasonRanking), times(1));
            verify(mapper).toEntity(updated1);
            verify(mapper).toEntity(updated2);
        }
    }

    @Test
    void processList_missingSeasonRanking_throwsIllegalArgumentException() {
        // Arrange
        CloseMonthUpdateAchievementCountersProcessor processor = newProcessor();

        GameSave gameSave = mock(GameSave.class);
        List<GameSaveAchievementCounter> countersIn = List.of(mock(GameSaveAchievementCounter.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveAchievementCounterProcessProvider.class, countersIn,
                GameSaveProcessProvider.class, gameSave
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        assertTrue(ex.getMessage().contains("List<%s>".formatted(GameSaveRankingSeason.class.getSimpleName())));
        verifyNoInteractions(mapper);
    }

    @Test
    void processList_missingGameSave_throwsIllegalArgumentException() {
        // Arrange
        CloseMonthUpdateAchievementCountersProcessor processor = newProcessor();

        List<GameSaveAchievementCounter> countersIn = List.of(mock(GameSaveAchievementCounter.class));
        List<GameSaveRankingSeason> seasonRanking = List.of(mock(GameSaveRankingSeason.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveAchievementCounterProcessProvider.class, countersIn
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CloseMonthUpdateRankingSeasonProcessor.class, seasonRanking
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        verifyNoInteractions(mapper);
    }

    @Test
    void processList_utilThrows_propagates() {
        // Arrange
        CloseMonthUpdateAchievementCountersProcessor processor = newProcessor();

        GameSave gameSave = mock(GameSave.class);
        List<GameSaveAchievementCounter> countersIn = List.of(mock(GameSaveAchievementCounter.class));
        List<GameSaveRankingSeason> seasonRanking = List.of(mock(GameSaveRankingSeason.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveAchievementCounterProcessProvider.class, countersIn,
                GameSaveProcessProvider.class, gameSave
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CloseMonthUpdateRankingSeasonProcessor.class, seasonRanking
        );

        RuntimeException ex = new RuntimeException("util failure");
        try (MockedStatic<AchievementCountersUtils> utils = Mockito.mockStatic(AchievementCountersUtils.class)) {
            utils.when(() -> AchievementCountersUtils.updateMonthCounters(countersIn, gameSave, seasonRanking))
                    .thenThrow(ex);

            // Act & Assert
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> processor.processList(dataMap, resultMap));
            assertSame(ex, thrown);
            utils.verify(() -> AchievementCountersUtils.updateMonthCounters(countersIn, gameSave, seasonRanking));
            verifyNoInteractions(mapper);
        }
    }

    @Test
    void processList_mapperThrows_propagates() {
        // Arrange
        CloseMonthUpdateAchievementCountersProcessor processor = newProcessor();

        GameSave gameSave = mock(GameSave.class);
        List<GameSaveAchievementCounter> countersIn = List.of(mock(GameSaveAchievementCounter.class));
        List<GameSaveRankingSeason> seasonRanking = List.of(mock(GameSaveRankingSeason.class));

        GameSaveAchievementCounter updated = new GameSaveAchievementCounter(87, UUID.randomUUID(), 5.0, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveAchievementCounterProcessProvider.class, countersIn,
                GameSaveProcessProvider.class, gameSave
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CloseMonthUpdateRankingSeasonProcessor.class, seasonRanking
        );

        try (MockedStatic<AchievementCountersUtils> utils = Mockito.mockStatic(AchievementCountersUtils.class)) {
            utils.when(() -> AchievementCountersUtils.updateMonthCounters(countersIn, gameSave, seasonRanking))
                    .thenReturn(List.of(updated));
            when(mapper.toEntity(any())).thenThrow(new RuntimeException("map fail"));

            // Act & Assert
            RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.processList(dataMap, resultMap));
            assertEquals("map fail", ex.getMessage());
            utils.verify(() -> AchievementCountersUtils.updateMonthCounters(countersIn, gameSave, seasonRanking));
            verify(mapper, times(1)).toEntity(updated);
        }
    }
}
