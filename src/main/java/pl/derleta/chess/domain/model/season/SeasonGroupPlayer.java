package pl.derleta.chess.domain.model.season;


import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;

import java.sql.Timestamp;
import java.util.UUID;

public record SeasonGroupPlayer(
        UUID id,
        GameSave gameSave,
        GameSaveSeason season,
        SeasonTournament tournament,
        SeasonTournamentPhase phase,
        SeasonPhaseGroup group,
        GameSavePlayer gameSavePlayer,
        Long playerId,
        Integer position,
        Integer points,
        Integer wins,
        Integer draws,
        Integer loses,
        Integer matches,
        Integer pairId,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {

    /**
     * A constant representing a "BYE" player, used in scenarios where a player is not present.
     * This player has a static UUID and a reference to the `GameSavePlayer.BYE_PLAYER`.
     */
    public static final SeasonGroupPlayer BYE_PLAYER = new SeasonGroupPlayer(
            new UUID(0L, 0L), // static UUID
            null, null, null, null, null, GameSavePlayer.BYE_PLAYER,
            null, null, null, null, null, null, null, null,
            null, null
    );

    // used for derby and other KnockOut pairing systems
    /**
     * The base value used for calculating seed scores in derby and other KnockOut pairing systems.
     */
    private static final int SEED_MAX_BASE_VALUE = 1000;

    /**
     * Calculates the seed score for the player based on the phase, group, and position.
     * The score is computed as:
     * (SEED\_MAX\_BASE\_VALUE - phaseId) * 10000 + groupId * 100 + (SEED\_MAX\_BASE\_VALUE - position).
     *
     * @return the calculated seed score
     */
    public int getSeedScore() {
        int phaseScore = SEED_MAX_BASE_VALUE - this.phase().phaseId();
        int groupScore = this.group().groupId();
        int positionScore = SEED_MAX_BASE_VALUE - this.position();
        return phaseScore * 10000 + groupScore * 100 + positionScore;
    }

    /**
     * Retrieves the display name of the player.
     *
     * @return the display name of the player
     * @throws IllegalArgumentException if the `gameSavePlayer` is null
     */
    public String getPlayerDisplayName() {
        if (gameSavePlayer == null) throw new IllegalArgumentException("GameSavePlayer cannot be null");
        return gameSavePlayer.displayName();
    }

    /**
     * Retrieves the global ranking position of the player.
     *
     * @return the global ranking position of the player
     */
    public Integer getGlobalPositon() {
        return gameSavePlayer().rankingGlobal().position();
    }

    /**
     * Retrieves the integer ID of the tournament associated with the player.
     *
     * @return the integer ID of the tournament
     */
    public Integer tournamentId() {
        return tournament().tournament().id();
    }

    /**
     * Retrieves the integer ID of the phase associated with the player.
     *
     * @return the integer ID of the phase
     */
    public Integer phaseId() {
        return phase().phaseId();
    }

    /**
     * Retrieves the unique identifier (UUID) of the game save associated with the player.
     *
     * @return the UUID of the game save
     */
    public UUID gameSaveId() {
        return gameSave().id();
    }

    /**
     * Retrieves the integer ID of the group associated with the player.
     *
     * @return the integer ID of the group
     */
    public Integer groupId() {
        return group().groupId();
    }

    /**
     * Retrieves the integer ID of the nationality region associated with the player.
     *
     * @return the integer ID of the nationality region
     */
    public Integer nationalityRegionId() {
        return gameSavePlayer().nationality().region().id();
    }

    /**
     * Retrieves the unique identifier (UUID) of the season associated with the player.
     *
     * @return the UUID of the season
     */
    public UUID seasonId() {
        return season().id();
    }

    /**
     * Retrieves the long ID of the player.
     *
     * @return the long ID of the player
     */
    public Long playerLongId() {
        return gameSavePlayer().playerId();
    }

}
