package pl.derleta.chess.step.process.event.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.mapper.game.GameScoreMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.EventGamesProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;
import pl.derleta.chess.util.GameUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor implementation for updating games during the COMPLETE_EVENT step.
 * This class extends the AListProcessor to handle the processing of game entities
 * based on the provided data and result maps.
 */
@Component
@StepProcessorFor(StepType.COMPLETE_EVENT)
public class CompleteEventUpdateGamesProcessor extends AListProcessor<GameEntity> {

    /**
     * Mapper for converting between Game and GameEntity objects.
     */
    private final GameMapper mapper;

    /**
     * Mapper for converting between GameScore and GameScoreEntity objects.
     */
    private final GameScoreMapper scoreMapper;

    /**
     * Constructs a new CompleteEventUpdateGamesProcessor.
     *
     * @param dataUpdater The updater responsible for persisting game data.
     * @param mapper      The mapper used to convert domain models to entities.
     * @param scoreMapper The mapper used to convert score entities to domain models.
     */
    public CompleteEventUpdateGamesProcessor(@NonNull GameProcessUpdater dataUpdater,
                                             @NonNull GameMapper mapper,
                                             @NonNull GameScoreMapper scoreMapper) {
        super(
                dataUpdater,
                List.of(EventGamesProcessProvider.class),
                List.of(CompleteEventCreateScoresProcessor.class),
                ProcessorOrder.COMPLETE_EVENT_UPDATE_GAMES
        );
        this.mapper = mapper;
        this.scoreMapper = scoreMapper;
    }

    /**
     * Processes the list of game entities based on the provided data and result maps.
     *
     * @param dataMap   A map containing data providers and their corresponding data.
     * @param resultMap A map containing step processors and their corresponding results.
     * @return A list of GameEntity objects representing the updated games.
     */
    @Override
    protected List<GameEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var games = getTypedList(dataMap, EventGamesProcessProvider.class, Game.class);
        var scoreEntities = getTypedList(resultMap, CompleteEventCreateScoresProcessor.class, GameScoreEntity.class);
        if (games == null || scoreEntities == null) return List.of();
        var scores = scoreEntities.stream().map(scoreMapper::toModel).toList();
        var result = GameUtils.updateGames(games, scores);
        return result.stream().map(mapper::toEntity).toList();
    }
}
