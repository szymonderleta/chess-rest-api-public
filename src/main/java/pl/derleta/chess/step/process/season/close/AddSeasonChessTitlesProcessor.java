package pl.derleta.chess.step.process.season.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveChessTitleEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.mapper.game.save.GameSaveChessTitleMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.ChessTitleCandidatesFromSeasonRankingProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveChessTitleProcessUpdater;
import pl.derleta.chess.util.ChessTitlesUtil;

import java.util.List;
import java.util.Map;


/**
 * A processor that handles the addition of chess titles for players based on season rankings
 * during the "close season" step of the game saving process.
 * Uses data from season rankings to determine and process chess title allocations.
 * <p>
 * This class extends {@code AListProcessor} with the type parameter {@code GameSaveChessTitleEntity},
 * which represents chess title entities to be saved.
 * <p>
 * Annotations:
 * - {@code Component}: Marks this class as a Spring-managed component.
 * - {@code StepProcessorFor(StepType.CLOSE_SEASON)}: Indicates that this processor is used
 * for the {@code CLOSE_SEASON} step type.
 * <p>
 * Dependencies:
 * - {@code GameSaveChessTitleProcessUpdater}: Handles the update logic for the chess titles
 * in the game save process.
 * - {@code GameSaveChessTitleMapper}: Responsible for mapping between model and entity
 * representations of chess titles.
 * <p>
 * The processor determines eligible players from season rankings using
 * {@code ChessTitleCandidatesFromSeasonRankingProcessorProvider} and applies the chess title logic
 * using the utility methods in {@code ChessTitlesUtil}.
 */
@Component
@StepProcessorFor(StepType.CLOSE_SEASON)
public class AddSeasonChessTitlesProcessor extends AListProcessor<GameSaveChessTitleEntity> {

    private final GameSaveChessTitleMapper mapper;

    public AddSeasonChessTitlesProcessor(GameSaveChessTitleProcessUpdater updater,
                                         GameSaveChessTitleMapper mapper) {
        super(
                updater,
                List.of(ChessTitleCandidatesFromSeasonRankingProcessProvider.class),
                ProcessorOrder.CLOSE_SEASON_ADD_SEASON_CHESS_TITLES
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of season ranking entries and converts them into chess title entities for a new season.
     *
     * @param dataMap   a map containing data from various {@code DataProvider} implementations.
     *                  This map is used to extract relevant season ranking data.
     * @param resultMap a map containing results from previous {@code StepProcessor} implementations.
     *                  This is not directly used in the current method.
     * @return a list of {@code GameSaveChessTitleEntity} objects representing the chess titles
     * awarded to players based on the season rankings.
     */
    @Override
    protected List<GameSaveChessTitleEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        List<GameSaveRankingSeason> entities = getTypedList(dataMap, ChessTitleCandidatesFromSeasonRankingProcessProvider.class, GameSaveRankingSeason.class);
        var chessTitles = ChessTitlesUtil.getNewSeasonChessTitles(entities);
        return chessTitles.stream()
                .map(mapper::toEntity)
                .toList();
    }

}
