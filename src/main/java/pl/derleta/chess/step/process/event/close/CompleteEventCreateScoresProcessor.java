package pl.derleta.chess.step.process.event.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.mapper.game.GameScoreMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.EventGamesProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameResultsProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameScoreTypesProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameScoreProcessUpdater;
import pl.derleta.chess.util.GameScoreUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor implementation for creating game scores during the COMPLETE_EVENT step.
 * This class extends the AListProcessor to handle the processing of game scores
 * based on the provided data and result maps.
 */
@Component
@StepProcessorFor(StepType.COMPLETE_EVENT)
public class CompleteEventCreateScoresProcessor extends AListProcessor<GameScoreEntity> {

    private final GameScoreMapper mapper;

    /**
     * Constructs a new CompleteEventCreateScoresProcessor.
     *
     * @param dataUpdater The updater responsible for persisting game score data.
     * @param mapper      The mapper used to convert domain models to entities.
     */
    public CompleteEventCreateScoresProcessor(@NonNull GameScoreProcessUpdater dataUpdater,
                                              @NonNull GameScoreMapper mapper) {
        super(
                dataUpdater,
                List.of(EventGamesProcessProvider.class, GameScoreTypesProcessProvider.class,
                        GameResultsProcessProvider.class),
                ProcessorOrder.COMPLETE_EVENT_CREATE_SCORES
        );
        this.mapper = mapper;
    }

    /**
     * Processes the list of game scores based on the provided data and result maps.
     *
     * @param dataMap   A map containing data providers and their corresponding data.
     * @param resultMap A map containing step processors and their corresponding results.
     * @return A list of GameScoreEntity objects representing the processed game scores.
     * @throws NullPointerException if the game collection is null.
     */
    @Override
    protected List<GameScoreEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var games = getTypedList(dataMap, EventGamesProcessProvider.class, Game.class);
        var scoreTypes = getTypedList(dataMap, GameScoreTypesProcessProvider.class, GameScoreType.class);
        var results = getTypedList(resultMap, GameResultsProcessProvider.class, GameResult.class);
        Objects.requireNonNull(games, "Collection might be empty but cannot be null");
        var result = GameScoreUtils.buildCpuVsCpuGameScores(games, scoreTypes, results);
        return result.stream().map(mapper::toEntity).toList();
    }
}
