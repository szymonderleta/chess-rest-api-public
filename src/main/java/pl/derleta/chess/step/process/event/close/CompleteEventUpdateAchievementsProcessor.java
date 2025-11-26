package pl.derleta.chess.step.process.event.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.EventPlayerGamesProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementCounterProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSavePlayerProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementProcessUpdater;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor for updating achievements during the completion of an event.
 * This class extends `AListProcessor` to handle a list of `GameSaveAchievementEntity` objects.
 *
 * <p>It is annotated with `@Component` to mark it as a Spring-managed bean and
 * `@StepProcessorFor` to associate it with the `COMPLETE_EVENT` step type.</p>
 *
 * <p>The processor uses the `GameSaveAchievementProcessUpdater` for data updates and the
 * `GameSaveAchievementMapper` for mapping between models and entities.</p>
 */
@Component
@StepProcessorFor(StepType.COMPLETE_EVENT)
public class CompleteEventUpdateAchievementsProcessor extends AListProcessor<GameSaveAchievementEntity> {

    private final GameSaveAchievementMapper mapper;

    /**
     * Constructs the processor with the required dependencies.
     *
     * @param dataUpdater The updater responsible for processing and updating achievement data.
     * @param mapper      The mapper used to convert between `GameSaveAchievement` and `GameSaveAchievementEntity`.
     */
    public CompleteEventUpdateAchievementsProcessor(@NonNull GameSaveAchievementProcessUpdater dataUpdater,
                                                    @NonNull GameSaveAchievementMapper mapper) {
        super(
                dataUpdater,
                List.of(GameSaveAchievementProcessProvider.class, GameSaveAchievementCounterProcessProvider.class,
                        GameSavePlayerProcessProvider.class, EventPlayerGamesProcessProvider.class),
                ProcessorOrder.COMPLETE_EVENT_UPDATE_ACHIEVEMENTS
        );
        this.mapper = mapper;
    }

    /**
     * Processes the list of achievements, counters, and games to update the player's achievements.
     *
     * @param dataMap   A map containing data providers and their corresponding data.
     * @param resultMap A map containing step processors and their results.
     * @return A list of updated `GameSaveAchievementEntity` objects.
     * @throws NullPointerException if the player data is missing.
     */
    @Override
    protected List<GameSaveAchievementEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        // Retrieve the list of achievements, counters, player, and games from the data map
        var achievements = getTypedList(dataMap, GameSaveAchievementProcessProvider.class, GameSaveAchievement.class);
        var counters = getTypedList(dataMap, GameSaveAchievementCounterProcessProvider.class, GameSaveAchievementCounter.class);
        var player = getTypedItem(dataMap, GameSavePlayerProcessProvider.class, GameSavePlayer.class);
        var games = getTypedList(dataMap, EventPlayerGamesProcessProvider.class, Game.class);

        // Ensure the player data is not null
        String message = String.format("%s data cannot be null", GameSavePlayer.class.getSimpleName());
        Objects.requireNonNull(player, message);

        // If there are no games, return an empty list
        if (games.isEmpty()) return List.of();

        // Update the achievements based on the provided data
        var result = GameSaveAchievementUtil.updateEventAchievements(achievements, counters, games, player);

        // Map the updated achievements to entities and return the result
        return result.stream().map(mapper::toEntity).toList();
    }
}
