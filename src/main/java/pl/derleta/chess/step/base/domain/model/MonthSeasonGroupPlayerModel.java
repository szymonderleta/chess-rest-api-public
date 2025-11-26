package pl.derleta.chess.step.base.domain.model;

import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;

import java.time.Month;
import java.util.List;


/**
 * Represents a model that encapsulates data for processing a group of players during a specific month and season in the context of various tournaments.
 * This model is used for handling data related to Swiss tournaments, leagues, the Cup of Nations, and MASTERS tournaments.
 *
 * @param month              the month corresponding to the group of players
 * @param season             the season during which the group is being processed
 * @param swissGroupPlayers  the list of players from other Swiss tournament groups who are eligible for promotion to higher-level Swiss tournament groups
 * @param rankingSeasons     the list of ranking season data entries representing candidates for the first phase of the Cup of Nations
 * @param leagueGroupPlayers the list of league group players who are candidates for the first phase of the Derby
 * @param medals             the list of medals representing candidates for the first phase of MASTERS tournaments
 */
public record MonthSeasonGroupPlayerModel(
        Month month,
        GameSaveSeason season,
        // store from others swiss tournament group players that will be selected to next higher swiss tournament group players
        List<SeasonGroupPlayer> swissGroupPlayers,
        // store candidates for 1st phase Cup of nations
        List<GameSaveRankingSeason> rankingSeasons,
        // store candidates for 1st phase Derby
        List<SeasonGroupPlayer> leagueGroupPlayers,
        // store candidates for 1st phase in MASTERS
        List<GameSaveMedal> medals
) implements ProcessModel {
}
