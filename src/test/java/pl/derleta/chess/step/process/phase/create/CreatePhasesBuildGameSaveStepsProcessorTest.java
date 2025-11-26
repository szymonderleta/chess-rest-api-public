package pl.derleta.chess.step.process.phase.create;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.mapper.game.save.GameSaveStepMapper;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.template.TempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveStepProcessUpdater;
import pl.derleta.chess.util.GameSaveStepUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;


class CreatePhasesBuildGameSaveStepsProcessorTest {

    private final GameSaveStepProcessUpdater updater = mock(GameSaveStepProcessUpdater.class);
    private final GameSaveStepMapper mapper = mock(GameSaveStepMapper.class);
    private final GameMapper gameMapper = mock(GameMapper.class);
    private final SeasonTournamentPhaseMapper seasonTournamentPhaseMapper = mock(SeasonTournamentPhaseMapper.class);

    private final CreatePhasesBuildGameSaveStepsProcessor processor = new CreatePhasesBuildGameSaveStepsProcessor(
            updater, mapper, gameMapper, seasonTournamentPhaseMapper
    );

    @Test
    void processList_validInputs_mapsStepsToEntities() {
        // Arrange
        List<TempCalendarEvent> tempCalendarEvents = List.of(mock(TempCalendarEvent.class));
        List<GameEntity> gameEntities = List.of(mock(GameEntity.class));
        List<SeasonTournamentPhaseEntity> phaseEntities = List.of(mock(SeasonTournamentPhaseEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TempCalendarEventProcessProvider.class, tempCalendarEvents
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreatePreSeasonGamesProcessor.class, gameEntities,
                CreateSeasonPhasesProcessor.class, phaseEntities
        );

        Game game = mock(Game.class);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        GameSaveStep step = mock(GameSaveStep.class);
        GameSaveStepEntity stepEntity = mock(GameSaveStepEntity.class);

        when(gameMapper.toModel(gameEntities.getFirst())).thenReturn(game);
        when(seasonTournamentPhaseMapper.toModel(phaseEntities.getFirst())).thenReturn(phase);
        when(mapper.toEntity(step)).thenReturn(stepEntity);

        try (var utilities = Mockito.mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildInCreatePhases(List.of(phase), List.of(game), tempCalendarEvents))
                    .thenReturn(List.of(step));

            // Act
            List<GameSaveStepEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(1, result.size());
            assertEquals(stepEntity, result.getFirst());
            verify(gameMapper, times(1)).toModel(gameEntities.getFirst());
            verify(seasonTournamentPhaseMapper, times(1)).toModel(phaseEntities.getFirst());
            verify(mapper, times(1)).toEntity(step);
        }
    }

    @Test
    void processList_multipleGamesAndPhases_processesAll() {
        // Arrange
        List<TempCalendarEvent> tempCalendarEvents = List.of(mock(TempCalendarEvent.class));
        List<GameEntity> gameEntities = List.of(mock(GameEntity.class), mock(GameEntity.class));
        List<SeasonTournamentPhaseEntity> phaseEntities = List.of(mock(SeasonTournamentPhaseEntity.class), mock(SeasonTournamentPhaseEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TempCalendarEventProcessProvider.class, tempCalendarEvents
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreatePreSeasonGamesProcessor.class, gameEntities,
                CreateSeasonPhasesProcessor.class, phaseEntities
        );

        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        GameSaveStep step1 = mock(GameSaveStep.class);
        GameSaveStep step2 = mock(GameSaveStep.class);
        GameSaveStepEntity stepEntity1 = mock(GameSaveStepEntity.class);
        GameSaveStepEntity stepEntity2 = mock(GameSaveStepEntity.class);

        when(gameMapper.toModel(gameEntities.get(0))).thenReturn(game1);
        when(gameMapper.toModel(gameEntities.get(1))).thenReturn(game2);
        when(seasonTournamentPhaseMapper.toModel(phaseEntities.get(0))).thenReturn(phase1);
        when(seasonTournamentPhaseMapper.toModel(phaseEntities.get(1))).thenReturn(phase2);
        when(mapper.toEntity(step1)).thenReturn(stepEntity1);
        when(mapper.toEntity(step2)).thenReturn(stepEntity2);

        try (var utilities = Mockito.mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildInCreatePhases(List.of(phase1, phase2), List.of(game1, game2), tempCalendarEvents))
                    .thenReturn(List.of(step1, step2));

            // Act
            List<GameSaveStepEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertEquals(stepEntity1, result.get(0));
            assertEquals(stepEntity2, result.get(1));
        }
    }

    @Test
    void processList_emptyGamesAndPhases_returnsEmptyList() {
        // Arrange
        List<TempCalendarEvent> tempCalendarEvents = List.of(mock(TempCalendarEvent.class));
        List<GameEntity> gameEntities = List.of(mock(GameEntity.class));
        List<SeasonTournamentPhaseEntity> phaseEntities = List.of(mock(SeasonTournamentPhaseEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TempCalendarEventProcessProvider.class, tempCalendarEvents
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreatePreSeasonGamesProcessor.class, gameEntities,
                CreateSeasonPhasesProcessor.class, phaseEntities
        );

        try (var utilities = Mockito.mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildInCreatePhases(List.of(), List.of(), tempCalendarEvents))
                    .thenReturn(List.of());

            // Act
            List<GameSaveStepEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(0, result.size());
        }
    }
}
