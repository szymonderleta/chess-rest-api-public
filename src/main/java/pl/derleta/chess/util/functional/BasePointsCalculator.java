package pl.derleta.chess.util.functional;

import pl.derleta.chess.domain.model.game.GameScore;

/**
 * Functional interface for calculating base points in a chess game.
 * This interface defines a single abstract method to compute the base points
 * based on the player's score, opponent's ranking position, and player's ranking position.
 */
@FunctionalInterface
public interface BasePointsCalculator {

    /**
     * Calculates the base points for a player in a chess game.
     *
     * @param playerScore        the score of the player; must not be null.
     * @param opponentRankingPos the ranking position of the opponent.
     * @param playerRankingPos   the ranking position of the player.
     * @return the calculated base points as an integer.
     */
    int calculateBasePoints(GameScore playerScore, int opponentRankingPos, int playerRankingPos);
}
