package pl.derleta.chess.step.process.month.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.game.save.GameSaveRankingGlobalMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveRankingGlobalProcessProvider;
import pl.derleta.chess.step.service.provider.game.MonthlyGamesProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveRankingGlobalProcessUpdater;
import pl.derleta.chess.util.ranking.RankingUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor for updating the global ranking during the "Close Month" step.
 * This class extends the `AListProcessor` to handle processing of
 * `GameSaveRankingGlobalEntity` objects.
 */
@Component
@StepProcessorFor(StepType.CLOSE_MONTH)
public class CloseMonthUpdateRankingGlobalProcessor extends AListProcessor<GameSaveRankingGlobalEntity> {

    private final GameSaveRankingGlobalMapper mapper;

    /**
     * Constructs a new `CloseMonthUpdateRankingGlobalProcessor`.
     *
     * @param dataUpdater the updater responsible for handling data updates
     * @param mapper      the mapper used to convert domain models to entities
     */
    public CloseMonthUpdateRankingGlobalProcessor(@NonNull GameSaveRankingGlobalProcessUpdater dataUpdater,
                                                  @NonNull GameSaveRankingGlobalMapper mapper) {
        super(
                dataUpdater,
                List.of(MonthlyGamesProcessProvider.class, GameSaveRankingGlobalProcessProvider.class, TempTournamentPhaseProcessProvider.class),
                ProcessorOrder.CLOSE_MONTH_UPDATE_RANKING_GLOBAL
        );
        this.mapper = mapper;
    }

    /**
     * Processes the input data to update the global ranking and returns the result as a list of entities.
     *
     * @param dataMap   a map containing the input data, where keys are provider classes and values are the data
     * @param resultMap a map containing intermediate results from other processors
     * @return a list of `GameSaveRankingGlobalEntity` objects representing the updated global ranking
     */
    @Override
    protected List<GameSaveRankingGlobalEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var templateData = getTypedList(dataMap, TempTournamentPhaseProcessProvider.class, TempTournamentPhase.class);
        var games = getTypedList(dataMap, MonthlyGamesProcessProvider.class, Game.class);
        var ranking = getTypedList(dataMap, GameSaveRankingGlobalProcessProvider.class, GameSaveRankingGlobal.class);

        if (games == null || games.isEmpty()) return List.of();

        var result = RankingUtils.updateGlobalRanking(ranking, games, templateData);
        return result.stream().map(mapper::toEntity).toList();
    }

}
