package pl.derleta.chess.step.process.season.close;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.step.base.domain.model.SeasonAchievementModel;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementProcessProvider;
import pl.derleta.chess.step.service.provider.model.SeasonAchievementsProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementProcessUpdater;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class UpdateSeasonAchievementsProcessorTest {

    private final GameSaveAchievementMapper mapper = mock(GameSaveAchievementMapper.class);
    private final GameSaveAchievementProcessUpdater updater = mock(GameSaveAchievementProcessUpdater.class);

    private final UpdateSeasonAchievementsProcessor processor =
            new UpdateSeasonAchievementsProcessor(updater, mapper);

    @Test
    void processList_validInputs_mapsUpdatedAchievements() {
        // Arrange
        SeasonAchievementModel seasonModel = mock(SeasonAchievementModel.class);
        GameSaveAchievement a1 = mock(GameSaveAchievement.class);
        GameSaveAchievement a2 = mock(GameSaveAchievement.class);
        List<GameSaveAchievement> input = List.of(a1, a2);
        GameSaveAchievement updated1 = mock(GameSaveAchievement.class);
        GameSaveAchievement updated2 = mock(GameSaveAchievement.class);
        GameSaveAchievementEntity e1 = mock(GameSaveAchievementEntity.class);
        GameSaveAchievementEntity e2 = mock(GameSaveAchievementEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                SeasonAchievementsProcessProvider.class, seasonModel,
                GameSaveAchievementProcessProvider.class, input
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        try (var utilities = Mockito.mockStatic(GameSaveAchievementUtil.class)) {
            utilities.when(() -> GameSaveAchievementUtil.updateSeasonAchievements(input, seasonModel))
                    .thenReturn(List.of(updated1, updated2));
            when(mapper.toEntity(updated1)).thenReturn(e1);
            when(mapper.toEntity(updated2)).thenReturn(e2);

            // Act
            List<GameSaveAchievementEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertSame(e1, result.get(0));
            assertSame(e2, result.get(1));
            verify(mapper, times(1)).toEntity(updated1);
            verify(mapper, times(1)).toEntity(updated2);
        }
    }

    @Test
    void processList_missingSeasonModel_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveAchievementProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_missingAchievements_throwsIllegalArgumentException() {
        // Arrange
        SeasonAchievementModel seasonModel = mock(SeasonAchievementModel.class);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                SeasonAchievementsProcessProvider.class, seasonModel
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_emptyAchievements_returnsEmpty() {
        // Arrange
        SeasonAchievementModel seasonModel = mock(SeasonAchievementModel.class);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                SeasonAchievementsProcessProvider.class, seasonModel,
                GameSaveAchievementProcessProvider.class, new ArrayList<GameSaveAchievement>()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        try (var utilities = Mockito.mockStatic(GameSaveAchievementUtil.class)) {
            utilities.when(() -> GameSaveAchievementUtil.updateSeasonAchievements(anyList(), eq(seasonModel)))
                    .thenReturn(List.of());

            // Act
            List<GameSaveAchievementEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void processList_seasonProviderWrongType_throwsIllegalArgumentExceptionWithMessage() {
        // Arrange: season provider present but wrong type, achievements present as an empty list to pass earlier checks
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                SeasonAchievementsProcessProvider.class, new Object(),
                GameSaveAchievementProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        assertEquals("Data must contain SeasonAchievementModel", ex.getMessage());
    }

    @Test
    void processList_achievementsProviderWrongType_throwsIllegalArgumentExceptionWithMessage() {
        // Arrange: season provider correct, achievement provider wrong type
        SeasonAchievementModel seasonModel = mock(SeasonAchievementModel.class);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                SeasonAchievementsProcessProvider.class, seasonModel,
                GameSaveAchievementProcessProvider.class, new Object()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        assertEquals("Data must contain List<GameSaveAchievement>", ex.getMessage());
    }

}
