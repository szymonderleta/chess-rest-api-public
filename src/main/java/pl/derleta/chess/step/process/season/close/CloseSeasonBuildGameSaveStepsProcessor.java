package pl.derleta.chess.step.process.season.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.mapper.game.save.GameSaveStepMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AItemProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveStepProcessUpdater;
import pl.derleta.chess.util.GameSaveStepUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor responsible for building game save steps during the "close season" process.
 * This processor maps the current season entity to a model, validates it, and creates
 * a corresponding game save step entity.
 */
@Component
@StepProcessorFor(StepType.CLOSE_SEASON)
public class CloseSeasonBuildGameSaveStepsProcessor extends AItemProcessor<GameSaveStepEntity> {

    private final GameSaveStepMapper mapper;
    private final GameSaveSeasonMapper gameSaveSeasonMapper;

    /**
     * Constructs a new instance of the processor.
     *
     * @param updater              the updater responsible for raw game save season processing
     * @param mapper               the mapper for converting between GameSaveStep models and entities
     * @param gameSaveSeasonMapper the mapper for converting between GameSaveSeason models and entities
     */
    public CloseSeasonBuildGameSaveStepsProcessor(@NonNull GameSaveStepProcessUpdater updater,
                                                  @NonNull GameSaveStepMapper mapper,
                                                  @NonNull GameSaveSeasonMapper gameSaveSeasonMapper) {
        super(
                updater,
                List.of(),
                List.of(CloseCurrentSeasonProcessor.class),
                ProcessorOrder.CLOSE_SEASON_BUILD_GAME_SAVE_STEPS
        );
        this.mapper = mapper;
        this.gameSaveSeasonMapper = gameSaveSeasonMapper;
    }

    /**
     * Processes the current season and builds a game save step entity.
     *
     * @param dataMap   a map containing data providers (not used in this implementation)
     * @param resultMap a map containing results from previous processors, including the current season entity
     * @return the created GameSaveStepEntity
     * @throws NullPointerException     if the mapped GameSaveSeason is null
     * @throws IllegalArgumentException if the current season entity is missing from the result map
     */
    @Override
    protected GameSaveStepEntity processItem(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var currentSeasonEntity = getTypedItem(resultMap, CloseCurrentSeasonProcessor.class, GameSaveSeasonEntity.class);
        var currentSeason = gameSaveSeasonMapper.toModel(currentSeasonEntity);
        Objects.requireNonNull(currentSeason, "GameSaveSeason cannot be null");
        var result = GameSaveStepUtils.buildInCloseSeason(currentSeason);
        return mapper.toEntity(result);
    }

}
