package pl.derleta.chess.step.process.season.create;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementCounterProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementCounterProcessUpdater;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.util.List;
import java.util.Map;


/**
 * Processor responsible for resetting or initializing game season achievement counters
 * during the "CREATE_SEASON" step within the processing pipeline. This processor works
 * with game save achievement counters, either resetting existing counters or creating
 * new ones based on predefined season achievements.
 * <p>
 * The processor operates on data provided by the {@code GameSaveAchievementCounterProcessProvider}
 * and uses the {@code GameSaveAchievementCounterMapper} to convert between achievement counter
 * domain models and their respective data entities.
 * <p>
 * This class extends {@code AListProcessor<GameSaveAchievementCounterEntity>}, leveraging
 * its base functionalities to process a list of data, handle persistence operations, and
 * update the processing context with results.
 * <p>
 * Annotation: {@code @StepProcessorFor} binds this processor to the "CREATE_SEASON" step type,
 * ensuring its execution during the corresponding step within the application's execution flow.
 */
@Component
@StepProcessorFor(StepType.CREATE_SEASON)
public class ResetSeasonAchievementCountersProcessor extends AListProcessor<GameSaveAchievementCounterEntity> {

    /**
     * The {@code mapper} is an instance of {@code GameSaveAchievementCounterMapper} used for
     * converting between {@code GameSaveAchievementCounter} domain models and
     * {@code GameSaveAchievementCounterEntity} data entities.
     * <p>
     * It provides the functionality to map domain-related objects into their respective
     * entity representations and vice versa, ensuring seamless integration and transformation
     * within the processing pipeline.
     * <p>
     * This instance is used primarily in resetting or creating game season achievement counters
     * and transforming these counters appropriately for persistence or further processing steps.
     */
    private final GameSaveAchievementCounterMapper mapper;

    /**
     * Constructs a processor responsible for resetting or creating season achievement counters.
     * The processor uses a process updater to manage saving data and a mapper
     * to convert between domain models and entities. It operates as part of the "CREATE_SEASON" step.
     *
     * @param updater the process updater used to save processed achievement counters. Must not be null.
     * @param mapper  the mapper used for converting between {@code GameSaveAchievementCounter} and
     *                {@code GameSaveAchievementCounterEntity} instances. Must not be null.
     */
    public ResetSeasonAchievementCountersProcessor(GameSaveAchievementCounterProcessUpdater updater,
                                                   GameSaveAchievementCounterMapper mapper) {
        super(
                updater,
                List.of(GameSaveAchievementCounterProcessProvider.class),
                ProcessorOrder.CREATE_SEASON_RESET_SEASON_ACHIEVEMENT_COUNTERS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of game save achievement counters by resetting existing counters
     * or creating new ones for each defined season achievement. The method transforms
     * the processed counters into entity objects to be used in later operations.
     *
     * @param dataMap   a map containing data providers as keys and corresponding objects as values.
     *                  Used to fetch the list of game save achievement counters.
     * @param resultMap a map containing step processors as keys and their results as values.
     *                  This may hold additional results from previous processing steps.
     * @return a list of {@code GameSaveAchievementCounterEntity} representing the processed
     * achievement counters for the season.
     */
    @Override
    protected List<GameSaveAchievementCounterEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        List<GameSaveAchievementCounter> gameSavePlayers = getTypedList(dataMap, GameSaveAchievementCounterProcessProvider.class, GameSaveAchievementCounter.class);
        return java.util.Arrays.stream(GameSaveAchievementUtil.SEASON_ACHIEVEMENT_COUNTERS)
                .mapToObj(achievementId -> gameSavePlayers.stream()
                        .filter(c -> c.achievementId() == achievementId)
                        .findFirst()
                        .map(GameSaveAchievementUtil::resetCounter)
                        .orElseGet(() -> GameSaveAchievementUtil.createNewCounter(gameSavePlayers, achievementId)))
                .map(mapper::toEntity)
                .toList();
    }

}
