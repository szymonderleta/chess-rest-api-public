package pl.derleta.chess.step.base.domain.model;

import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;

import java.util.List;


/**
 * Represents the achievements of a player in a tournament.
 * This model includes details about the player, their trophies,
 * and their previously earned medals.
 *
 * @param gameSavePlayer The player associated with the tournament achievements.
 * @param trophies       A list of trophies earned by the player in the tournament.
 * @param previousMedals A list of medals the player has earned in previous tournaments.
 */
public record TournamentAchievementModel(
        GameSavePlayer gameSavePlayer,
        List<GameSaveTrophy> trophies,
        List<GameSaveMedal> previousMedals
) implements ProcessModel {
}
