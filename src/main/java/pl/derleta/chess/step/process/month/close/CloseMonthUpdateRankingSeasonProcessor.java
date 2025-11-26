package pl.derleta.chess.step.process.month.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveRankingSeasonProcessProvider;
import pl.derleta.chess.step.service.provider.game.MonthlyGamesProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveRankingSeasonProcessUpdater;
import pl.derleta.chess.util.ranking.RankingUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor for updating the seasonal ranking during the "Close Month" step.
 * This processor extends the `AListProcessor` to handle a list of `GameSaveRankingSeasonEntity` objects.
 * It uses the `GameSaveRankingSeasonMapper` to map domain models to entities and processes data
 * provided by `MonthlyGamesProcessProvider` and `GameSaveRankingSeasonProcessProvider`.
 */
@Component
@StepProcessorFor(StepType.CLOSE_MONTH)
public class CloseMonthUpdateRankingSeasonProcessor extends AListProcessor<GameSaveRankingSeasonEntity> {

    private final GameSaveRankingSeasonMapper mapper;

    /**
     * Constructs a new `CloseMonthUpdateRankingSeasonProcessor`.
     *
     * @param dataUpdater the updater responsible for handling data updates
     * @param mapper      the mapper used to convert domain models to entities
     */
    public CloseMonthUpdateRankingSeasonProcessor(@NonNull GameSaveRankingSeasonProcessUpdater dataUpdater,
                                                  @NonNull GameSaveRankingSeasonMapper mapper) {
        super(
                dataUpdater,
                List.of(MonthlyGamesProcessProvider.class, GameSaveRankingSeasonProcessProvider.class, TempTournamentPhaseProcessProvider.class),
                ProcessorOrder.CLOSE_MONTH_UPDATE_RANKING_SEASON
        );
        this.mapper = mapper;
    }

    /**
     * Processes the provided data to update the seasonal ranking.
     *
     * @param dataMap   A map containing data from various providers. Expected keys:
     *                  - `MonthlyGamesProcessProvider.class`: List of `Game` objects.
     *                  - `GameSaveRankingSeasonProcessProvider.class`: List of `GameSaveRankingSeason` objects.
     * @param resultMap A map containing results from previous processors (not used here).
     * @return A list of `GameSaveRankingSeasonEntity` objects representing the updated seasonal ranking.
     */
    @Override
    protected List<GameSaveRankingSeasonEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var games = getTypedList(dataMap, MonthlyGamesProcessProvider.class, Game.class);
        var ranking = getTypedList(dataMap, GameSaveRankingSeasonProcessProvider.class, GameSaveRankingSeason.class);
        var templateData = getTypedList(dataMap, TempTournamentPhaseProcessProvider.class, TempTournamentPhase.class);

        if (games == null || games.isEmpty()) return List.of();
        var result = RankingUtils.updateSeasonRanking(ranking, games, templateData);
        return result.stream().map(mapper::toEntity).toList();

    }

}
