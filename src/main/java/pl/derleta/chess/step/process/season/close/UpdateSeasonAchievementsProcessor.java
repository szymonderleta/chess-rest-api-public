package pl.derleta.chess.step.process.season.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.step.base.domain.model.SeasonAchievementModel;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementProcessProvider;
import pl.derleta.chess.step.service.provider.model.SeasonAchievementsProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementProcessUpdater;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.util.List;
import java.util.Map;


/**
 * Processor responsible for updating season achievements for game save achievements
 * during the closing phase of the season. This class extends {@code AListProcessor}
 * and operates on {@code GameSaveAchievementEntity} entities.
 * <p>
 * The processing logic updates achievements based on the current season's data, using
 * relevant providers and mappers to handle data transformations and persistence.
 * <p>
 * Annotated with {@code @StepProcessorFor} to associate it with the {@code CLOSE_SEASON}
 * step type.
 */
@Component
@StepProcessorFor(StepType.CLOSE_SEASON)
public class UpdateSeasonAchievementsProcessor extends AListProcessor<GameSaveAchievementEntity> {

    private final GameSaveAchievementMapper mapper;

    public UpdateSeasonAchievementsProcessor(GameSaveAchievementProcessUpdater updater,
                                             GameSaveAchievementMapper mapper) {
        super(
                updater,
                List.of(SeasonAchievementsProcessProvider.class, GameSaveAchievementProcessProvider.class),
                ProcessorOrder.CLOSE_SEASON_UPDATE_SEASON_ACHIEVEMENTS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of game save achievements by updating their season achievements based on the provided data map.
     *
     * @param dataMap   a map containing data required for processing. It should include:
     *                  - an instance of {@code SeasonAchievementsProcessProvider} associated with {@code SeasonAchievementModel}.
     *                  - a list of {@code GameSaveAchievement} associated with {@code GameSaveAchievementProcessProvider}.
     * @param resultMap a map containing results from previous step processors, although it is not used in this method.
     * @return a list of {@code GameSaveAchievementEntity} which are updated with season achievements data.
     * @throws IllegalArgumentException if the required data (e.g., {@code SeasonAchievementModel} or list of {@code GameSaveAchievement})
     *                                  is not available or is of an incorrect type in the provided data map.
     */
    @Override
    protected List<GameSaveAchievementEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        // Check if the required providers exist in the map
        if (!dataMap.containsKey(SeasonAchievementsProcessProvider.class)) {
            throw new IllegalArgumentException("Data must contain %s".formatted(SeasonAchievementModel.class.getSimpleName()));
        }

        if (!dataMap.containsKey(GameSaveAchievementProcessProvider.class)) {
            throw new IllegalArgumentException("Data must contain List<%s>".formatted(GameSaveAchievement.class.getSimpleName()));
        }

        Object obj = dataMap.get(SeasonAchievementsProcessProvider.class);
        if (!(obj instanceof SeasonAchievementModel)) {
            throw new IllegalArgumentException("Data must contain %s".formatted(SeasonAchievementModel.class.getSimpleName()));
        }

        Object achievementsObj = dataMap.get(GameSaveAchievementProcessProvider.class);
        if (!(achievementsObj instanceof List<?>)) {
            throw new IllegalArgumentException("Data must contain List<%s>".formatted(GameSaveAchievement.class.getSimpleName()));
        }

        // If the achievement list is empty, return an empty list
        if (((List<?>) achievementsObj).isEmpty()) return List.of();

        SeasonAchievementModel seasonAchievementModel = getTypedItem(dataMap, SeasonAchievementsProcessProvider.class, SeasonAchievementModel.class);
        List<GameSaveAchievement> entities = getTypedList(dataMap, GameSaveAchievementProcessProvider.class, GameSaveAchievement.class);
        var result = GameSaveAchievementUtil.updateSeasonAchievements(entities, seasonAchievementModel);
        return result.stream().map(mapper::toEntity).toList();
    }

}
