package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.RankingData;
import pl.derleta.chess.domain.model.ModelData;

import java.sql.Timestamp;
import java.util.UUID;

/**
 * Represents a global ranking entry for a game save.
 * This record contains information about a player's ranking position, points, and statistics.
 */
public record GameSaveRankingGlobal(
        UUID id,
        UUID gameSaveId,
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
     * Retrieves the region ID of the player's nationality.
     *
     * @return the region ID as an Integer
     */
    public Integer nationalityRegionId() {
        return gameSavePlayer.nationality().region().id();
    }

    /**
     * Retrieves the nationality ID of the game save player.
     *
     * @return the nationality ID as an Integer
     */
    public Integer gameSavePlayerNationalityId() {
        return gameSavePlayer.nationality().id();
    }
}
