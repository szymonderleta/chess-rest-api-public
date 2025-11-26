// java
package pl.derleta.chess.step.process.season.create;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.domain.raw.GameSaveSeasonRaw;
import pl.derleta.chess.domain.raw.SeasonTournamentRaw;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.template.TempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveStepProcessUpdater;
import pl.derleta.chess.util.GameSaveStepUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CreateSeasonBuildGameSaveStepsProcessorTest {

    @Mock
    private GameSaveStepProcessUpdater updater;

    @Mock
    private pl.derleta.chess.mapper.game.save.GameSaveStepMapper mapper;

    private CreateSeasonBuildGameSaveStepsProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new CreateSeasonBuildGameSaveStepsProcessor(updater, mapper);
    }

    @Test
    void processList_validInput_returnsMappedEntities() {
        // Arrange
        List<TempCalendarEvent> tempEvents = List.of(mock(TempCalendarEvent.class));
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        List<SeasonTournamentRaw> rawTournaments = List.of(mock(SeasonTournamentRaw.class));

        GameSaveStep model1 = mock(GameSaveStep.class);
        GameSaveStep model2 = mock(GameSaveStep.class);
        GameSaveStepEntity entity1 = mock(GameSaveStepEntity.class);
        GameSaveStepEntity entity2 = mock(GameSaveStepEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TempCalendarEventProcessProvider.class, tempEvents
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreateGameSeasonProcessor.class, rawSeason,
                CreateSeasonTournamentProcessor.class, rawTournaments
        );

        try (MockedStatic<GameSaveStepUtils> utilities = mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildInCreateSeason(rawSeason, rawTournaments, tempEvents))
                    .thenReturn(List.of(model1, model2));

            when(mapper.toEntity(model1)).thenReturn(entity1);
            when(mapper.toEntity(model2)).thenReturn(entity2);

            // Act
            List<GameSaveStepEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertThat(result).containsExactly(entity1, entity2);
            verify(mapper).toEntity(model1);
            verify(mapper).toEntity(model2);
        }
    }

    @Test
    void processList_emptyBuildResult_returnsEmptyList() {
        // Arrange
        List<TempCalendarEvent> tempEvents = List.of(mock(TempCalendarEvent.class));
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        List<SeasonTournamentRaw> rawTournaments = List.of(mock(SeasonTournamentRaw.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TempCalendarEventProcessProvider.class, tempEvents
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreateGameSeasonProcessor.class, rawSeason,
                CreateSeasonTournamentProcessor.class, rawTournaments
        );

        try (MockedStatic<GameSaveStepUtils> utilities = mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildInCreateSeason(rawSeason, rawTournaments, tempEvents))
                    .thenReturn(List.of());

            // Act
            List<GameSaveStepEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertThat(result).isEmpty();
            verifyNoInteractions(mapper);
        }
    }
}