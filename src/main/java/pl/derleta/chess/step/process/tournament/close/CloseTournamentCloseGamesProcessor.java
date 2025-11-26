package pl.derleta.chess.step.process.tournament.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.UnfinishedTournamentGamesProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor for closing games in a tournament during the "Close Tournament" step.
 * This class extends `AListProcessor` to process a list of `GameEntity` objects.
 */
@Component
@StepProcessorFor(StepType.CLOSE_TOURNAMENT)
public class CloseTournamentCloseGamesProcessor extends AListProcessor<GameEntity> {

    /**
     * Mapper for converting between `Game` and `GameEntity` objects.
     */
    private final GameMapper mapper;

    /**
     * Constructs the processor with the required updater and mapper.
     *
     * @param updater the updater responsible for processing game entities
     * @param mapper  the mapper for converting between `Game` and `GameEntity`
     */
    public CloseTournamentCloseGamesProcessor(GameProcessUpdater updater,
                                              GameMapper mapper) {
        super(
                updater,
                List.of(UnfinishedTournamentGamesProcessProvider.class),
                ProcessorOrder.CLOSE_TOURNAMENT_CLOSE_GAMES
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of unfinished games, updating their status to "closed" and setting the updated timestamp.
     *
     * @param dataMap   a map containing data providers and their associated data
     * @param resultMap a map containing step processors and their results
     * @return a list of `GameEntity` objects with updated status and timestamp
     * @throws NullPointerException if the list of games is null
     */
    @Override
    protected List<GameEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var games = getTypedList(dataMap, UnfinishedTournamentGamesProcessProvider.class, Game.class);
        Objects.requireNonNull(games, "Collection might be empty but cannot be null");
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return games.stream()
                .map(mapper::toEntity)
                .peek(entity -> {
                    entity.setStatus(StatusFactory.CLOSED_ENTITY);
                    entity.setUpdatedAt(now);
                })
                .toList();
    }

}
