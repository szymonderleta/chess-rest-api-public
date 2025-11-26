package pl.derleta.chess.step.base.domain.model;

import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;

import java.util.List;

/**
 * Store data for generating SeasonGroupPlayer entities.
 * @param finishedSeasons store number of finished seasons for target gameSave
 * @param season store previous Season should be the last finished season
 * @param tempTournamentPhases store template data of tournament phases like promotion or degradation position, group size, etc.
 * @param rankingGlobal store global ranking from previous season, or before current season starts
 * @param rankingSeason store season ranking from the previous season, used to get X the best players for Challenge tournaments purposes
 * @param leagueGroupPlayers store last finished league group players, null if no previous league data is available
 * @param worldCupGroupPlayers store group players from the last finished World Cup, null if no previous World Cup data is available
 * @param continentalCupGroupPlayers store group players from the last finished Continental Cup, null if no previous Continental Cup data is available
 */
public record PreviousSeasonGroupPlayerModel(
        int finishedSeasons,
        GameSaveSeason season,
        List<TempTournamentPhase> tempTournamentPhases,
        List<GameSaveRankingGlobal> rankingGlobal,
        List<GameSaveRankingSeason> rankingSeason,
        List<SeasonGroupPlayer> leagueGroupPlayers,
        List<SeasonGroupPlayer> worldCupGroupPlayers,
        List<SeasonGroupPlayer> continentalCupGroupPlayers
) implements ProcessModel {
}
