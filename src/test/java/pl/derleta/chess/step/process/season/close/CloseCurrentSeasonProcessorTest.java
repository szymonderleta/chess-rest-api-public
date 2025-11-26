package pl.derleta.chess.step.process.season.close;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveSeasonProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveSeasonProcessUpdater;

import java.sql.Timestamp;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class CloseCurrentSeasonProcessorTest {

    private final GameSaveSeasonMapper mapper = mock(GameSaveSeasonMapper.class);
    private final GameSaveSeasonProcessUpdater updater = mock(GameSaveSeasonProcessUpdater.class);

    private final CloseCurrentSeasonProcessor processor =
            new CloseCurrentSeasonProcessor(updater, mapper);

    @Test
    void processItem_validSeason_setsFinishedStatusAndUpdatesTimestamp() {
        // Arrange
        GameSaveSeason model = mock(GameSaveSeason.class);
        GameSaveSeasonEntity entity = new GameSaveSeasonEntity();
        when(mapper.toEntity(model)).thenReturn(entity);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveSeasonProcessProvider.class, model
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        GameSaveSeasonEntity result = processor.processItem(dataMap, resultMap);

        // Assert
        assertSame(entity, result);
        assertSame(StatusFactory.FINISHED_ENTITY, result.getStatus());
        Timestamp updatedAt = result.getUpdatedAt();
        assertNotNull(updatedAt);
    }

    @Test
    void processItem_missingProvider_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processItem(dataMap, resultMap));
    }


    @Test
    void processItem_nullModel_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        dataMap.put(GameSaveSeasonProcessProvider.class, null);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processItem(dataMap, resultMap));
    }

}
