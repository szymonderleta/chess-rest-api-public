// java
package pl.derleta.chess.step.process.season.close;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.mapper.game.save.GameSaveStepMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.service.updater.game.GameSaveStepProcessUpdater;
import pl.derleta.chess.util.GameSaveStepUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CloseSeasonBuildGameSaveStepsProcessorTest {

    @Test
    void processItem_validSeason_returnsMappedEntity() {
        // Arrange
        GameSaveStepProcessUpdater updater = mock(GameSaveStepProcessUpdater.class);
        GameSaveStepMapper mapper = mock(GameSaveStepMapper.class);
        GameSaveSeasonMapper seasonMapper = mock(GameSaveSeasonMapper.class);

        CloseSeasonBuildGameSaveStepsProcessor processor =
                new CloseSeasonBuildGameSaveStepsProcessor(updater, mapper, seasonMapper);

        GameSaveSeasonEntity seasonEntity = mock(GameSaveSeasonEntity.class);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CloseCurrentSeasonProcessor.class, seasonEntity
        );

        GameSaveSeason seasonModel = mock(GameSaveSeason.class);
        when(seasonMapper.toModel(seasonEntity)).thenReturn(seasonModel);

        GameSaveStep stepModel = mock(GameSaveStep.class);
        GameSaveStepEntity expectedEntity = mock(GameSaveStepEntity.class);

        try (var utilities = Mockito.mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildInCloseSeason(seasonModel)).thenReturn(stepModel);
            when(mapper.toEntity(stepModel)).thenReturn(expectedEntity);

            // Act
            GameSaveStepEntity result = processor.processItem(Map.of(), resultMap);

            // Assert
            assertSame(expectedEntity, result);
            verify(seasonMapper, times(1)).toModel(seasonEntity);
            verify(mapper, times(1)).toEntity(stepModel);
        }
    }

    @Test
    void processItem_missingCurrentSeason_throwsIllegalArgumentException() {
        // Arrange
        GameSaveStepProcessUpdater updater = mock(GameSaveStepProcessUpdater.class);
        GameSaveStepMapper mapper = mock(GameSaveStepMapper.class);
        GameSaveSeasonMapper seasonMapper = mock(GameSaveSeasonMapper.class);

        CloseSeasonBuildGameSaveStepsProcessor processor =
                new CloseSeasonBuildGameSaveStepsProcessor(updater, mapper, seasonMapper);

        Map<Class<? extends StepProcessor>, Object> emptyResultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processItem(Map.of(), emptyResultMap));
    }

    @Test
    void processItem_nullMappedSeason_throwsNullPointerExceptionWithMessage() {
        // Arrange
        GameSaveStepProcessUpdater updater = mock(GameSaveStepProcessUpdater.class);
        GameSaveStepMapper mapper = mock(GameSaveStepMapper.class);
        GameSaveSeasonMapper seasonMapper = mock(GameSaveSeasonMapper.class);

        CloseSeasonBuildGameSaveStepsProcessor processor =
                new CloseSeasonBuildGameSaveStepsProcessor(updater, mapper, seasonMapper);

        GameSaveSeasonEntity seasonEntity = mock(GameSaveSeasonEntity.class);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CloseCurrentSeasonProcessor.class, seasonEntity
        );

        when(seasonMapper.toModel(seasonEntity)).thenReturn(null);

        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> processor.processItem(Map.of(), resultMap));
        assertEquals("GameSaveSeason cannot be null", ex.getMessage());
        verify(seasonMapper, times(1)).toModel(seasonEntity);
        verifyNoInteractions(mapper);
    }
}