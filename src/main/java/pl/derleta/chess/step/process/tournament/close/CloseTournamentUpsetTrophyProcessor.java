package pl.derleta.chess.step.process.tournament.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveTrophyEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.mapper.game.save.GameSaveTrophyMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AItemProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.TournamentGameSaveTrophyProcessProvider;
import pl.derleta.chess.step.service.provider.season.TournamentPlayerPositionProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;
import pl.derleta.chess.step.service.updater.game.GameSaveTrophyProcessUpdater;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;
import pl.derleta.chess.util.tournament.TrophyUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor for handling the "Upset Trophy" creation during the "Close Tournament" step.
 * This class extends the AItemProcessor to process a single GameSaveTrophyEntity object
 * based on player scores and current trophy data.
 */
@Component
@StepProcessorFor(StepType.CLOSE_TOURNAMENT)
public class CloseTournamentUpsetTrophyProcessor extends AItemProcessor<GameSaveTrophyEntity> {

    /**
     * Mapper for converting domain models to GameSaveTrophyEntity objects.
     */
    private final GameSaveTrophyMapper mapper;

    /**
     * Constructs the processor with the required updater and mapper.
     *
     * @param updater the updater responsible for handling GameSaveTrophyEntity updates
     * @param mapper  the mapper for converting domain models to entities
     */
    public CloseTournamentUpsetTrophyProcessor(GameSaveTrophyProcessUpdater updater,
                                               GameSaveTrophyMapper mapper) {
        super(
                updater,
                List.of(TournamentPlayerPositionProcessProvider.class, TournamentGameSaveTrophyProcessProvider.class),
                ProcessorOrder.CLOSE_TOURNAMENT_UPSET_TROPHY
        );
        this.mapper = mapper;
    }

    /**
     * Processes a single GameSaveTrophyEntity object based on the provided data and result maps.
     * If both player scores and current trophy data are null, it returns null.
     * If only player scores are null, maps the current trophy to an entity.
     * Otherwise, updates the trophy using player scores and maps the result to an entity.
     *
     * @param dataMap   a map containing data provided by various DataProviders
     * @param resultMap a map containing results from previous StepProcessors
     * @return a GameSaveTrophyEntity object representing the processed trophy, or null if no data is available
     */
    @Override
    protected GameSaveTrophyEntity processItem(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var playerScore = getTypedItem(dataMap, SeasonTournamentPhaseProcessUpdater.class, SeasonGroupPlayer.class);
        var currentTrophy = getTypedItem(resultMap, GameProcessUpdater.class, GameSaveTrophy.class);
        if (playerScore == null && currentTrophy == null) return null;
        if (playerScore == null) return mapper.toEntity(currentTrophy);
        var result = TrophyUtils.updateGameSaveTrophy(playerScore, currentTrophy);
        return mapper.toEntity(result);
    }

}
