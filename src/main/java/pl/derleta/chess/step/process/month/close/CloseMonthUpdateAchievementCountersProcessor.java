package pl.derleta.chess.step.process.month.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementCounterProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementCounterProcessUpdater;
import pl.derleta.chess.util.AchievementCountersUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor for updating achievement counters during the "Close Month" step.
 * <p>
 * This class is responsible for processing and updating the achievement counters
 * for a specific game save based on the monthly ranking data. It extends the
 * `AListProcessor` to handle a list of `GameSaveAchievementCounterEntity` objects.
 * </p>
 */
@Component
@StepProcessorFor(StepType.CLOSE_MONTH)
public class CloseMonthUpdateAchievementCountersProcessor extends AListProcessor<GameSaveAchievementCounterEntity> {

    private final GameSaveAchievementCounterMapper mapper;

    /**
     * Constructs a new instance of the processor.
     *
     * @param dataUpdater The updater responsible for persisting achievement counter data.
     * @param mapper      The mapper for converting between achievement-counter entities and models.
     */
    public CloseMonthUpdateAchievementCountersProcessor(@NonNull GameSaveAchievementCounterProcessUpdater dataUpdater,
                                                        @NonNull GameSaveAchievementCounterMapper mapper) {
        super(
                dataUpdater,
                // Providers for retrieving necessary data
                List.of(GameSaveAchievementCounterProcessProvider.class, GameSaveProcessProvider.class),
                // Processors for handling related steps
                List.of(CloseMonthUpdateRankingSeasonProcessor.class),
                ProcessorOrder.CLOSE_MONTH_UPDATE_ACHIEVEMENT_COUNTERS
        );
        this.mapper = mapper;
    }

    /**
     * Processes the list of achievement counters for the "Close Month" step.
     *
     * @param dataMap   A map containing data provided by various data providers.
     * @param resultMap A map containing results from other processors in the step.
     * @return A list of updated `GameSaveAchievementCounterEntity` objects.
     */
    @Override
    protected List<GameSaveAchievementCounterEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        // Retrieve the game save data
        var gameSave = getTypedItem(dataMap, GameSaveProcessProvider.class, GameSave.class);
        // Retrieve the list of achievement counters
        var achievementCounters = getTypedList(dataMap, GameSaveAchievementCounterProcessProvider.class, GameSaveAchievementCounter.class);
        // Retrieve the season ranking data
        var seasonRanking = getTypedList(resultMap, CloseMonthUpdateRankingSeasonProcessor.class, GameSaveRankingSeason.class);

        // Ensure required data is not null
        String messageSeasonRanking = String.format("%s collection data cannot be null", GameSaveRankingSeason.class.getSimpleName());
        Objects.requireNonNull(seasonRanking, messageSeasonRanking);
        String messageGameSave = String.format("%s data cannot be null", GameSave.class.getSimpleName());
        Objects.requireNonNull(gameSave, messageGameSave);

        // Update the achievement counters based on the game save and season ranking
        var result = AchievementCountersUtils.updateMonthCounters(achievementCounters, gameSave, seasonRanking);
        // Convert the updated counters back to entities
        return result.stream().map(mapper::toEntity).toList();
    }

}
