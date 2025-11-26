package pl.derleta.chess.step.process.phase.update;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.mapper.game.save.GameSaveStepMapper;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveStepProcessUpdater;
import pl.derleta.chess.util.GameSaveStepUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor for building game save steps during the "UPDATE_PHASE" step.
 * This class processes data and maps it to entities required for saving game steps
 * in the "UPDATE_PHASE" phase.
 */
@Component
@StepProcessorFor(StepType.UPDATE_PHASE)
public class UpdatePhaseBuildGameSaveStepsProcessor extends AListProcessor<GameSaveStepEntity> {

    private final GameSaveStepMapper mapper;
    private final GameMapper gameMapper;
    private final SeasonGroupPlayerMapper seasonGroupPlayerMapper;

    /**
     * Constructs a new UpdatePhaseBuildGameSaveStepsProcessor.
     *
     * @param updater                 The updater responsible for processing game save steps.
     * @param mapper                  The mapper for converting between GameSaveStep models and entities.
     * @param gameMapper              The mapper for converting between Game models and entities.
     * @param seasonGroupPlayerMapper The mapper for converting between SeasonGroupPlayer models and entities.
     */
    public UpdatePhaseBuildGameSaveStepsProcessor(@NonNull GameSaveStepProcessUpdater updater,
                                                  @NonNull GameSaveStepMapper mapper,
                                                  @NonNull GameMapper gameMapper,
                                                  @NonNull SeasonGroupPlayerMapper seasonGroupPlayerMapper) {
        super(
                updater,
                List.of(),
                List.of(UpdatePhaseCreateGamesProcessor.class, UpdatePhaseCreateGroupPlayersProcessor.class),
                ProcessorOrder.UPDATE_PHASE_BUILD_GAME_SAVE_STEPS
        );
        this.mapper = mapper;
        this.gameMapper = gameMapper;
        this.seasonGroupPlayerMapper = seasonGroupPlayerMapper;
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
        var gameEntities = getTypedList(resultMap, UpdatePhaseCreateGamesProcessor.class, GameEntity.class);
        var groupPlayerEntities = getTypedList(resultMap, UpdatePhaseCreateGroupPlayersProcessor.class, SeasonGroupPlayerEntity.class);

        var games = gameEntities.stream().map(gameMapper::toModel).toList();
        var groupPlayers = groupPlayerEntities.stream().map(seasonGroupPlayerMapper::toModel).toList();

        var result = GameSaveStepUtils.buildEventSteps(groupPlayers, games);
        return result.stream().map(mapper::toEntity).toList();
    }
}
