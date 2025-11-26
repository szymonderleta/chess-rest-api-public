package pl.derleta.chess.step.service.provider.model;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.service.game.save.*;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.domain.model.SeasonAchievementModel;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.util.List;
import java.util.UUID;


/**
 * Service provider responsible for processing and retrieving season achievements data for a specific game save.
 * It integrates with various providers to gather information such as awards, medals, rankings, achievement counters,
 * and other metrics related to a game save's season performance.
 */
@Service
@RequiredArgsConstructor
public class SeasonAchievementsProcessProvider implements DataProvider {

    private final GameSaveAwardProvider gameSaveAwardProvider;
    private final GameSaveMedalProvider gameSaveMedalProvider;
    private final GameSaveRankingSeasonProvider rankingSeasonProvider;
    private final GameSaveAchievementCounterProvider gameSaveAchievementCounterProvider;
    private final GameSavePlayerProvider gameSavePlayerProvider;
    private final GameProvider gameProvider;


    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Fetches the data required for processing based on the provided game save ID and additional arguments.
     * This method processes the data for a specific game save and season to produce a model containing
     * season achievements, player awards, medals, rankings, and other metrics.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       the additional arguments containing context information required for processing, such as the game save season
     * @return a {@link StepDataResult} containing the processed model data encapsulated as {@link SeasonAchievementModel}
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSaveSeason gameSaveSeason = DataForProcessorUtil.extractSingleGameSaveSeasonArg(args);
        final UUID gameSavePlayerId = gameSaveSeason.gameSavePlayerUUID();
        final Integer rankingId = gameSaveSeason.rankingId();

        int distinctChessTitles = gameSavePlayerProvider.findByGameSaveAndPlayerId(gameSaveId, gameSavePlayerId).titles().size();
        int distinctPlayerAwards = gameSaveAwardProvider.countDistinctAwardId(gameSaveId, gameSavePlayerId);
        List<GameSaveAward> playerSeasonAwards = gameSaveAwardProvider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, gameSaveSeason.id(), gameSavePlayerId);
        List<GameSaveMedal> playerSeasonMedals = gameSaveMedalProvider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, gameSaveSeason.id(), gameSavePlayerId);
        GameSaveRankingSeason rankingSeason = rankingSeasonProvider.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, gameSavePlayerId);
        GameSaveAchievementCounter mvpAchievementCounter = gameSaveAchievementCounterProvider.findByGameSaveIdAndAchievementId(gameSaveId, GameSaveAchievementUtil.MVP_IN_SINGLE_SEASON_ACHIEVEMENT_ID);
        int gamesAgainstGrandMasters = gameProvider.countGamesAgainstGrandMastersInSeason(gameSaveId, gameSaveSeason.id(), gameSavePlayerId);
        int winsInSwissGames = gameProvider.countSwissWinsInSeason(gameSaveId, gameSaveSeason.id(), gameSavePlayerId);
        SeasonAchievementModel modelData = new SeasonAchievementModel(
                distinctChessTitles,
                distinctPlayerAwards,
                playerSeasonAwards,
                playerSeasonMedals,
                rankingSeason,
                mvpAchievementCounter,
                gamesAgainstGrandMasters,
                winsInSwissGames
        );
        return new StepDataResult<>(modelData);
    }

}
