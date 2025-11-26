package pl.derleta.chess.step.process.month.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.step.base.domain.model.MonthAchievementModel;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider;
import pl.derleta.chess.step.service.provider.game.MonthlyPlayerGamesProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementProcessUpdater;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor for updating monthly achievements during the "Close Month" step.
 * <p>
 * This processor is responsible for handling the logic to update achievements
 * for a specific game save based on the monthly ranking, history, and games data.
 * It extends the `AListProcessor` to process a list of `GameSaveAchievementEntity` objects.
 * </p>
 */
@Component
@StepProcessorFor(StepType.CLOSE_MONTH)
public class CloseMonthUpdateAchievementsProcessor extends AListProcessor<GameSaveAchievementEntity> {

    private final GameSaveAchievementMapper mapper;
    private final GameSaveAchievementCounterMapper counterMapper;

    /**
     * Constructs a new instance of the processor.
     *
     * @param dataUpdater   The updater responsible for persisting achievement data.
     * @param mapper        The mapper for converting between achievement entities and models.
     * @param counterMapper The mapper for converting between achievement counter-entities and models.
     */
    public CloseMonthUpdateAchievementsProcessor(@NonNull GameSaveAchievementProcessUpdater dataUpdater,
                                                 @NonNull GameSaveAchievementMapper mapper,
                                                 @NonNull GameSaveAchievementCounterMapper counterMapper) {
        super(
                dataUpdater,
                // Providers for retrieving necessary data
                List.of(GameSaveAchievementProcessProvider.class, GameSaveProcessProvider.class,
                        MonthlyPlayerGamesProcessProvider.class),
                // Processors for handling related steps
                List.of(CloseMonthUpdateRankingSeasonProcessor.class, CloseMonthUpdateRankingGlobalProcessor.class,
                        CloseMonthUpdateRankingHistoryProcessor.class, CloseMonthUpdateAchievementCountersProcessor.class),
                ProcessorOrder.CLOSE_MONTH_UPDATE_ACHIEVEMENT_COUNTERS
        );
        this.mapper = mapper;
        this.counterMapper = counterMapper;
    }

    /**
     * Processes the list of achievements for the "Close Month" step.
     *
     * @param dataMap   A map containing data provided by various data providers.
     * @param resultMap A map containing results from other processors in the step.
     * @return A list of updated `GameSaveAchievementEntity` objects.
     */
    @Override
    protected List<GameSaveAchievementEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        // Retrieve the game save data
        var gameSave = getTypedItem(dataMap, GameSaveProcessProvider.class, GameSave.class);
        // Retrieve the list of achievements
        var achievements = getTypedList(dataMap, GameSaveAchievementProcessProvider.class, GameSaveAchievement.class);
        // Retrieve the list of games played in the month
        var games = getTypedList(dataMap, MonthlyPlayerGamesProcessProvider.class, Game.class);

        // Retrieve the ranking data for the month
        var ranking = getTypedList(resultMap, CloseMonthUpdateRankingSeasonProcessor.class, GameSaveRankingSeason.class);
        // Retrieve the ranking history
        var history = getTypedItem(resultMap, CloseMonthUpdateRankingHistoryProcessor.class, GameSaveRankingHistory.class);
        // Retrieve the achievement counters
        var counterEntities = getTypedList(resultMap, CloseMonthUpdateAchievementCountersProcessor.class, GameSaveAchievementCounterEntity.class);
        var counters = counterEntities.stream().map(counterMapper::toModel).toList();

        // Ensure required data is not null
        String messageSeasonRanking = String.format("%s collection data cannot be null", GameSaveRankingSeason.class.getSimpleName());
        Objects.requireNonNull(ranking, messageSeasonRanking);
        String messageGameSave = String.format("%s data cannot be null", GameSave.class.getSimpleName());
        Objects.requireNonNull(gameSave, messageGameSave);

        // Create the model for processing achievements
        MonthAchievementModel model = new MonthAchievementModel(gameSave, ranking, history, games, counters);
        // Update the achievements based on the model
        var result = GameSaveAchievementUtil.updateMonthAchievements(achievements, model);
        // Convert the updated achievements back to entities
        return result.stream().map(mapper::toEntity).toList();
    }
}
