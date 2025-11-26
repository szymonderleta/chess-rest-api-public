package pl.derleta.chess.step.process.month.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveAwardEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.mapper.game.save.GameSaveAwardMapper;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.step.base.domain.model.MonthAwardModel;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.*;
import pl.derleta.chess.step.service.provider.season.SeasonTournamentProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAwardProcessUpdater;
import pl.derleta.chess.util.AwardUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor responsible for updating awards at the end of the month.
 * This class extends the `AListProcessor` to handle the processing of `GameSaveAwardEntity` objects.
 * It uses various data providers and mappers to retrieve, process, and update awards based on the current season's data.
 */
@Component
@StepProcessorFor(StepType.CLOSE_MONTH)
public class CloseMonthUpdateAwardsProcessor extends AListProcessor<GameSaveAwardEntity> {

    private final GameSaveAwardMapper mapper; // Mapper for converting between award entities and models.
    private final GameSaveRankingSeasonMapper rankingSeasonMapper; // Mapper for converting between ranking season entities and models.

    /**
     * Constructs a new instance of the processor with the required dependencies.
     *
     * @param dataUpdater         The updater responsible for persisting award updates.
     * @param mapper              The mapper for converting award entities to models and vice versa.
     * @param rankingSeasonMapper The mapper for converting ranking season entities to models.
     */
    public CloseMonthUpdateAwardsProcessor(@NonNull GameSaveAwardProcessUpdater dataUpdater,
                                           @NonNull GameSaveAwardMapper mapper,
                                           @NonNull GameSaveRankingSeasonMapper rankingSeasonMapper) {
        super(
                dataUpdater,
                List.of(AwardTrophyScoresProcessProvider.class, AwardBlackWinsGamesProcessProvider.class,
                        AwardCheckmateWinsGamesProcessProvider.class, AwardSwissWinsGamesProcessProvider.class,
                        SeasonGameSaveAwardProcessProvider.class, GameSaveSeasonProcessProvider.class),
                List.of(CloseMonthUpdateRankingSeasonProcessor.class),
                ProcessorOrder.CLOSE_MONTH_UPDATE_AWARDS
        );
        this.mapper = mapper;
        this.rankingSeasonMapper = rankingSeasonMapper;
    }

    /**
     * Processes the list of awards for the current season.
     *
     * @param dataMap   A map containing data provided by various data providers.
     * @param resultMap A map containing results from previous processors.
     * @return A list of updated `GameSaveAwardEntity` objects.
     * <p>
     * The method performs the following steps:
     * - Retrieves the current season from the result map.
     * - Retrieves medals, top games, and rankings from the data map and result map.
     * - Converts ranking season entities to models.
     * - Retrieves the current season's awards.
     * - Builds a `MonthAwardModel` using the retrieved data.
     * - Updates the awards using the `AwardUtils.updateAwards` method.
     * - Maps the updated awards back to entities and returns them.
     */
    @Override
    protected List<GameSaveAwardEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var season = getTypedItem(resultMap, SeasonTournamentProcessProvider.class, GameSaveSeason.class);
        // get all medals from candidates in the current season
        var gameSaveMedals = getTypedList(dataMap, AwardTrophyScoresProcessProvider.class, GameSaveMedal.class);
        // get top games for black wins, checkmate wins, swiss wins
        var blackWinsGames = getTypedList(dataMap, AwardBlackWinsGamesProcessProvider.class, Game.class);
        var checkmateWinsGames = getTypedList(dataMap, AwardCheckmateWinsGamesProcessProvider.class, Game.class);
        var swissWinsGames = getTypedList(dataMap, AwardSwissWinsGamesProcessProvider.class, Game.class);
        // get season ranking from previous processor
        var rankingSeasonEntities = getTypedList(resultMap, CloseMonthUpdateRankingSeasonProcessor.class, GameSaveRankingSeasonEntity.class);
        var rankingSeason = rankingSeasonEntities.stream().map(rankingSeasonMapper::toModel).toList();
        // get awards from the current season
        var awards = getTypedList(dataMap, SeasonGameSaveAwardProcessProvider.class, GameSaveAward.class);
        // build model
        var model = new MonthAwardModel(season, rankingSeason, gameSaveMedals, blackWinsGames, checkmateWinsGames, swissWinsGames);
        // update awards
        var result = AwardUtils.updateAwards(awards, model);
        return result.stream().map(mapper::toEntity).toList();
    }

}
