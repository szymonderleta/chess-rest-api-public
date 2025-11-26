package pl.derleta.chess.step.process.tournament.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.step.base.domain.model.CountModelData;
import pl.derleta.chess.step.base.domain.model.TournamentAchievementModel;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.*;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementProcessUpdater;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor for updating achievements during the "Close Tournament" step.
 * This class extends the `AListProcessor` to handle processing of `GameSaveAchievementEntity` objects.
 * It is annotated as a Spring component and is registered for the `CLOSE_TOURNAMENT` step type.
 */
@Component
@StepProcessorFor(StepType.CLOSE_TOURNAMENT)
public class CloseTournamentUpdateAchievementsProcessor extends AListProcessor<GameSaveAchievementEntity> {

    private final GameSaveAchievementMapper mapper;

    /**
     * Constructs a new instance of the processor.
     *
     * @param updater The updater responsible for processing `GameSaveAchievementEntity` objects.
     * @param mapper  The mapper used to convert `GameSaveAchievement` objects to `GameSaveAchievementEntity` objects.
     */
    public CloseTournamentUpdateAchievementsProcessor(GameSaveAchievementProcessUpdater updater,
                                                      GameSaveAchievementMapper mapper) {
        super(
                updater,
                // List of required data providers for this processor
                List.of(GameSaveAchievementProcessProvider.class, GameSavePlayerProcessProvider.class,
                        GameSaveGoldTrophyProcessProvider.class, GameSavePreviousMedalsProcessProvider.class,
                        TournamentWinGamesCounterProcessProvider.class),
                // List of required processors for this processor
                List.of(CloseTournamentCreateMedalsProcessor.class),
                // Defines the order of this processor in the "Close Tournament" step
                ProcessorOrder.CLOSE_TOURNAMENT_UPDATE_ACHIEVEMENTS
        );
        this.mapper = mapper;
    }

    /**
     * Processes the input data and generates a list of `GameSaveAchievementEntity` objects.
     *
     * @param dataMap   A map containing data provided by the required data providers.
     * @param resultMap A map containing results from the required processors.
     * @return A list of `GameSaveAchievementEntity` objects.
     * @throws NullPointerException if any required data (e.g., `gameSavePlayer`, `achievements`, or `medals`) is null.
     */
    @Override
    protected List<GameSaveAchievementEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        // Retrieve the list of achievements from the data map
        var achievements = getTypedList(dataMap, GameSaveAchievementProcessProvider.class, GameSaveAchievement.class);
        // Retrieve the game save player from the data map
        var gameSavePlayer = getTypedItem(dataMap, GameSavePlayerProcessProvider.class, GameSavePlayer.class);
        // Retrieve the list of trophies from the data map
        var trophies = getTypedList(dataMap, GameSaveGoldTrophyProcessProvider.class, GameSaveTrophy.class);
        // Retrieve the list of previous medals from the data map
        var previousMedals = getTypedList(dataMap, GameSavePreviousMedalsProcessProvider.class, GameSaveMedal.class);

        var winsCount = getTypedItem(dataMap, TournamentWinGamesCounterProcessProvider.class, CountModelData.class);

        // Retrieve the list of medals from the result map
        var medals = getTypedList(resultMap, CloseTournamentCreateMedalsProcessor.class, GameSaveMedal.class);

        // Ensure all required data is present
        Objects.requireNonNull(gameSavePlayer, "GameSavePlayer cannot be null");
        Objects.requireNonNull(achievements, "Achievement items cannot be null");
        Objects.requireNonNull(medals, "GameSaveMedal items cannot be null");

        // Create a model for tournament achievements
        TournamentAchievementModel model = new TournamentAchievementModel(gameSavePlayer, trophies, previousMedals);

        // Update the tournament achievements and map them to entities
        var result = GameSaveAchievementUtil.updateTournamentAchievements(achievements, medals, model, winsCount.count());
        return result.stream().map(mapper::toEntity).toList();
    }
}
