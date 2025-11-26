package pl.derleta.chess.step.process.month.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.mapper.game.save.GameSaveRankingGlobalMapper;
import pl.derleta.chess.mapper.game.save.GameSaveRankingHistoryMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AItemProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveRankingHistoryProcessUpdater;
import pl.derleta.chess.util.ranking.RankingUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor for updating the ranking history during the "close month" step.
 * This processor retrieves the player's ranking history from the global ranking data
 * and maps it to a `GameSaveRankingHistoryEntity`.
 */
@Component
@StepProcessorFor(StepType.CLOSE_MONTH)
public class CloseMonthUpdateRankingHistoryProcessor extends AItemProcessor<GameSaveRankingHistoryEntity> {

    private final GameSaveRankingHistoryMapper mapper;
    private final GameSaveRankingGlobalMapper globalMapper;

    /**
     * Constructs a new instance of the processor.
     *
     * @param dataUpdater the updater responsible for persisting the processed data
     * @param mapper      the mapper used to convert ranking history models to entities
     */
    public CloseMonthUpdateRankingHistoryProcessor(@NonNull GameSaveRankingHistoryProcessUpdater dataUpdater,
                                                   @NonNull GameSaveRankingHistoryMapper mapper,
                                                   @NonNull GameSaveRankingGlobalMapper globalMapper) {
        super(
                dataUpdater,
                List.of(GameSaveProcessProvider.class), // Required data providers
                List.of(CloseMonthUpdateRankingGlobalProcessor.class), // Required processors
                ProcessorOrder.CLOSE_MONTH_UPDATE_RANKING_HISTORY // Processor execution order
        );
        this.mapper = mapper;
        this.globalMapper = globalMapper;
    }

    /**
     * Processes a single item by retrieving the player's ranking history from the global ranking data
     * and mapping it to a `GameSaveRankingHistoryEntity`.
     *
     * @param dataMap   a map containing data provided by the required data providers
     * @param resultMap a map containing results from the required processors
     * @return the mapped `GameSaveRankingHistoryEntity`, or `null` if no ranking history is found
     */
    @Override
    protected GameSaveRankingHistoryEntity processItem(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var gameSave = getTypedItem(dataMap, GameSaveProcessProvider.class, GameSave.class);

        var rankingGlobalEntity = getTypedList(resultMap, CloseMonthUpdateRankingGlobalProcessor.class, GameSaveRankingGlobalEntity.class);
        var rankingGlobal = rankingGlobalEntity.stream().map(globalMapper::toModel).toList();
        var result = RankingUtils.getPlayerHistoryFromGlobal(rankingGlobal, gameSave);
        if (result == null) return null;
        return mapper.toEntity(result);
    }

}
