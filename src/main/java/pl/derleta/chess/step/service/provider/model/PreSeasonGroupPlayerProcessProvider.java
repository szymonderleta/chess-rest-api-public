package pl.derleta.chess.step.service.provider.model;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.service.game.save.GameSaveRankingGlobalProvider;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonProvider;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.temp.TempTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.domain.model.PreviousSeasonGroupPlayerModel;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.util.tournament.TournamentUtils.TOP_SEASON_PLAYERS_FOR_FOURTH_CHALLENGE;
import static pl.derleta.chess.util.tournament.TournamentUtils.TOP_SEASON_PLAYERS_FOR_WINNING_CHALLENGE;


/**
 * Provides data aggregation for processing pre-season group player information.
 * This class forms part of the preparation stage in the game save lifecycle,
 * gathering necessary season-specific data, tournament details, and player group
 * statistics for the processing layer.
 * <p>
 * This service interacts with multiple providers to fetch and compile data,
 * including game save seasons, global player rankings, season-specific rankings,
 * and tournament group stages. It accounts for specific game rules such as
 * season completion count and odd/even year logic to retrieve tournament-related data.
 * <p>
 * Dependencies:
 * - {@code GameSaveSeasonProvider} for retrieving season data.
 * - {@code SeasonGroupPlayerProvider} for fetching group player data by parameters.
 * - {@code GameSaveRankingGlobalProvider} for getting global player rankings.
 * - {@code GameSaveRankingSeasonProvider} for fetching season-specific player rankings.
 * - {@code TempTournamentPhaseProvider} for retrieving temporary tournament phases.
 * <p>
 * Implements the {@code DataProvider} interface to provide a contract
 * for supplying data required by the processing framework.
 */
@Service
@RequiredArgsConstructor
public class PreSeasonGroupPlayerProcessProvider implements DataProvider {

    private final GameSaveSeasonProvider gameSaveSeasonProvider;
    private final SeasonGroupPlayerProvider seasonGroupPlayerProvider;
    private final GameSaveRankingGlobalProvider gameSaveRankingGlobalProvider;
    private final GameSaveRankingSeasonProvider gameSaveRankingSeasonProvider;
    private final TempTournamentPhaseProvider tempTournamentPhaseProvider;

    /**
     * Retrieves data for processing based on the given game save identifier.
     * The method aggregates data related to the current season, previous seasons,
     * tournaments, and group players including rankings and player group stages.
     *
     * @param gameSaveId the unique identifier of the game save for which the data is to be processed
     * @return a {@code StepDataResult} containing the data model that encapsulates season,
     * tournament, ranking, and group player information
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        // seasons data
        GameSaveSeason currentSeason = gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId);
        GameSaveSeason previousSeason = null;
        int completedSeasons = gameSaveSeasonProvider.countFinishedByGameSaveId(gameSaveId);

        // tournaments, group players data
        List<TempTournamentPhase> tempTournamentPhases = tempTournamentPhaseProvider.getAll();
        List<GameSaveRankingGlobal> rankingGlobal = gameSaveRankingGlobalProvider.findAllByGameSaveId(gameSaveId);
        List<GameSaveRankingSeason> rankingSeason = null;
        List<SeasonGroupPlayer> leagueGroupPlayers = null;
        List<SeasonGroupPlayer> worldCupGroupPlayers = null;
        List<SeasonGroupPlayer> continentalCupGroupPlayers = null;

        boolean oddYear = currentSeason.year() % 2 == 1;

        if (completedSeasons > 0) {
            previousSeason = gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId);
            leagueGroupPlayers = seasonGroupPlayerProvider.findAllByGameSaveIdAndSeasonIdAndTournamentId(gameSaveId, currentSeason.id(), TournamentUtils.LEAGUE_ID);
            int rankingSeasonTopSize = oddYear ? TOP_SEASON_PLAYERS_FOR_WINNING_CHALLENGE : TOP_SEASON_PLAYERS_FOR_FOURTH_CHALLENGE;
            rankingSeason = gameSaveRankingSeasonProvider.findTopPlayers(gameSaveId, previousSeason.year(), rankingSeasonTopSize);
        }
        if (completedSeasons >= 2) {
            if (!oddYear) {
                worldCupGroupPlayers = seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(gameSaveId, currentSeason.id(),
                        TournamentUtils.WORLD_CUP_ID, TournamentUtils.CONTINENTAL_CUP_PROMOTION_PHASE_IDS);
            }
            continentalCupGroupPlayers = seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(gameSaveId, currentSeason.id(),
                    TournamentUtils.CONTINENTAL_CUP_ID, TournamentUtils.WORLD_CUP_PROMOTION_PHASE_IDS);
        }

        PreviousSeasonGroupPlayerModel modelData = new PreviousSeasonGroupPlayerModel(
                completedSeasons,
                previousSeason,
                tempTournamentPhases,
                rankingGlobal,
                rankingSeason,
                leagueGroupPlayers,
                worldCupGroupPlayers,
                continentalCupGroupPlayers
        );
        return new StepDataResult<>(modelData);
    }

}
