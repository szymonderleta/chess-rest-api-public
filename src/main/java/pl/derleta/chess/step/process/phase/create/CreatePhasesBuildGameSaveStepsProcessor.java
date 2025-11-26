package pl.derleta.chess.step.process.phase.create;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.mapper.game.save.GameSaveStepMapper;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.template.TempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveStepProcessUpdater;
import pl.derleta.chess.util.GameSaveStepUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor for building game save steps during the "CREATE_PHASES" step.
 * This class is responsible for processing data and mapping it to entities
 * required for saving game steps in the "CREATE_PHASES" phase.
 */
@Component
@StepProcessorFor(StepType.CREATE_PHASES)
public class CreatePhasesBuildGameSaveStepsProcessor extends AListProcessor<GameSaveStepEntity> {

    private final GameSaveStepMapper mapper;

    private final GameMapper gameMapper;
    private final SeasonTournamentPhaseMapper seasonTournamentPhaseMapper;

    /**
     * Constructs a new CreatePhasesBuildGameSaveStepsProcessor.
     *
     * @param updater                     The updater responsible for processing game save steps.
     * @param mapper                      The mapper for converting between GameSaveStep models and entities.
     * @param gameMapper                  The mapper for converting between Game models and entities.
     * @param seasonTournamentPhaseMapper The mapper for converting between SeasonTournamentPhase models and entities.
     */
    public CreatePhasesBuildGameSaveStepsProcessor(@NonNull GameSaveStepProcessUpdater updater,
                                                   @NonNull GameSaveStepMapper mapper,
                                                   @NonNull GameMapper gameMapper,
                                                   @NonNull SeasonTournamentPhaseMapper seasonTournamentPhaseMapper) {
        super(
                updater,
                List.of(TempCalendarEventProcessProvider.class),
                List.of(CreateSeasonPhasesProcessor.class, CreatePreSeasonGamesProcessor.class),
                ProcessorOrder.CREATE_PHASES_BUILD_GAME_SAVE_STEPS
        );
        this.mapper = mapper;
        this.gameMapper = gameMapper;
        this.seasonTournamentPhaseMapper = seasonTournamentPhaseMapper;
    }

    /**
     * Processes the input data and maps it to a list of GameSaveStepEntity objects.
     *
     * @param dataMap   A map containing data provided by DataProviders.
     * @param resultMap A map containing results from other StepProcessors.
     * @return A list of GameSaveStepEntity objects representing the processed game save steps.
     */
    @Override
    protected List<GameSaveStepEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var tempCalendarEvents = getTypedList(dataMap, TempCalendarEventProcessProvider.class, TempCalendarEvent.class);

        var gameEntities = getTypedList(resultMap, CreatePreSeasonGamesProcessor.class, GameEntity.class);
        var phaseEntities = getTypedList(resultMap, CreateSeasonPhasesProcessor.class, SeasonTournamentPhaseEntity.class);

        var games = gameEntities.stream().map(gameMapper::toModel).toList();
        var phases = phaseEntities.stream().map(seasonTournamentPhaseMapper::toModel).toList();

        var result = GameSaveStepUtils.buildInCreatePhases(phases, games, tempCalendarEvents);
        return result.stream().map(mapper::toEntity).toList();
    }
}
