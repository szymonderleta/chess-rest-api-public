package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.RankingData;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.ChessTitle;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

/**
 * Represents a season ranking entry for a game save.
 * This record contains information about a player's ranking position, points, and statistics.
 */
public record GameSaveRankingSeason(
        UUID id,
        UUID gameSaveId,
        Integer rankingId,
        GameSavePlayer gameSavePlayer,
        Integer position,
        Integer difference,
        Integer points,
        Integer actualWinInRow,
        Integer bestWinInRow,
        Float winRatio,
        Integer wins,
        Integer draws,
        Integer loses,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData, RankingData {

    /**
     * Calculates the ratio of losses to the total number of games played.
     * <p>
     * This method divides the number of losses by the total games played.
     * If the total number of games is zero, the result will be NaN.
     * </p>
     *
     * @return the ratio of losses as a double
     */
    public double losesRatio() {
        return (double) loses / totalGames();
    }

    /**
     * Calculates the total number of games played by the player.
     * <p>
     * This method sums up the number of wins, draws, and losses
     * to determine the total games played.
     * </p>
     *
     * @return the total number of games played
     */
    @Override
    public int totalGames() {
        return wins + draws + loses;
    }

    /**
     * Retrieves the unique identifier (UUID) of the game save player.
     *
     * @return the UUID of the game save player
     */
    public UUID gameSavePlayerId() {
        return gameSavePlayer.id();
    }

    /**
     * Retrieves the player ID as Long from the game save player.
     *
     * @return the player ID as Long
     */
    public Long gameSavePlayerLongId() {
        return gameSavePlayer.playerId();
    }

    /**
     * Retrieves the gender ID of the game save player.
     *
     * @return the gender ID as an Integer
     */
    public Integer gameSavePlayerGenderId() {
        return gameSavePlayer.gender().id();
    }

    /**
     * Retrieves the list of chess titles associated with the game save player.
     *
     * @return a list of ChessTitle objects
     */
    public List<ChessTitle> gameSavePlayerTitles() {
        return gameSavePlayer.titles();
    }

}
