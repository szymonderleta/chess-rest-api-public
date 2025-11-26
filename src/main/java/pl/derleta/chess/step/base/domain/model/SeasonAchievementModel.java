package pl.derleta.chess.step.base.domain.model;

import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;

import java.util.List;


/**
 * Represents the achievement model for a specific season within a game save.
 * This record encapsulates various statistics, awards, medals, and ranking information
 * related to a player's performance during a season.
 *
 * @param distinctPlayerAwards    the number of distinct awards achieved by the player in the season
 * @param playerAwards            a list of awards the player has earned during the season in the game save
 * @param playerMedals            a list of medals the player has earned during the season in the game save
 * @param seasonRanking           the player's ranking data for the specific season in the game save
 * @param mvpAchievementCounter   the count of monthly Most Valuable Player (MVP) awards earned during the season
 * @param gamesAgainstGrandMaster the number of season games played against grand masters (WGM and GM titles)
 * @param winsInSwissGames        the count of games won in Swiss tournament-type games during the season
 */
public record SeasonAchievementModel(
        int distinctChessTitles, // number of distinct chess titles for game save and player
        int distinctPlayerAwards,// number of distinct awards for game save and player
        List<GameSaveAward> playerAwards, // only season awards of a game save the owner
        List<GameSaveMedal> playerMedals, // only season medals of a game save the owner
        GameSaveRankingSeason seasonRanking, // players season ranking data of a game save the owner
        GameSaveAchievementCounter mvpAchievementCounter,// number of month MVPs during the season
        int gamesAgainstGrandMaster, // count of seasonGames against grand masters (WGM and GM titles)
        int winsInSwissGames // count of won in Swiss tournament type games
) implements ProcessModel {
}
