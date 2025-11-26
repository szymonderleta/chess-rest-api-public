package pl.derleta.chess.step.process.season.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonGameProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;

import java.util.List;
import java.util.Map;


/**
 * A processor responsible for handling unfinished games during the closure of a season. It extends
 * {@link AListProcessor} and overrides the process logic to transform unfinished {@link Game} objects
 * into {@link GameEntity} objects with an updated status.
 * <p>
 * This processor is associated with the {@link StepType#CLOSE_SEASON} step and is annotated with {@link Component}
 * and {@link StepProcessorFor} to denote its specific functionality.
 * <p>
 * The processor primarily retrieves unfinished games from the provided data map, converts them to {@link GameEntity},
 * updates their status to closed, and returns the processed entities as a list. If no games are available or
 * invalid inputs are provided, it returns an empty list.
 * <p>
 * Constructor dependencies:
 * - {@link GameProcessUpdater} for managing game updates.
 * - {@link GameMapper} for converting {@link Game} objects to {@link GameEntity}.
 * <p>
 * Processor order:
 * Defined by {@link ProcessorOrder#CLOSE_SEASON_CLOSE_UNFINISHED_SEASON_GAMES}.
 */
@Component
@StepProcessorFor(StepType.CLOSE_SEASON)
public class CloseUnfinishedSeasonGamesProcessor extends AListProcessor<GameEntity> {

    private final GameMapper mapper;

    public CloseUnfinishedSeasonGamesProcessor(GameProcessUpdater updater,
                                               GameMapper mapper) {
        super(
                updater,
                List.of(UnfinishedSeasonGameProcessProvider.class),
                ProcessorOrder.CLOSE_SEASON_CLOSE_UNFINISHED_SEASON_GAMES
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of unfinished season games by transforming them into {@link GameEntity} objects
     * with an updated status. If no relevant data is found or the provided data is invalid, an empty
     * list is returned.
     *
     * @param dataMap   a map containing data providers and their corresponding data. It must include an
     *                  entry for {@link UnfinishedSeasonGameProcessProvider} providing a list of
     *                  {@link Game} objects.
     * @param resultMap a map containing step processors and their corresponding results. This parameter
     *                  is not used in the current implementation but must be provided.
     * @return a list of {@link GameEntity} objects, each with the status set to {@link StatusFactory#CLOSED_ENTITY}.
     * Returns an empty list if no valid games are provided in the data map.
     * @throws IllegalArgumentException if the data map does not contain {@link UnfinishedSeasonGameProcessProvider},
     *                                  or if the associated value is not a non-empty list of {@link Game} objects.
     */
    @Override
    protected List<GameEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        // Check if the provider exists in the map
        if (!dataMap.containsKey(UnfinishedSeasonGameProcessProvider.class)) {
            throw new IllegalArgumentException("Data must contain List<Game>");
        }

        Object obj = dataMap.get(UnfinishedSeasonGameProcessProvider.class);
        if (!(obj instanceof List<?>) || ((List<?>) obj).isEmpty()) {
            // Return an empty list when the list is empty
            return List.of();
        }

        List<Game> items = getTypedList(dataMap, UnfinishedSeasonGameProcessProvider.class, Game.class);
        StatusEntity statusEntity = StatusFactory.CLOSED_ENTITY;
        List<GameEntity> entities = items.stream()
                .map(mapper::toEntity)
                .toList();
        entities.forEach(entity -> entity.setStatus(statusEntity));
        return entities;
    }

}
