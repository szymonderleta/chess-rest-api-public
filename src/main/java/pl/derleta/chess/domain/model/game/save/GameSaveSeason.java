package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.Ranking;
import pl.derleta.chess.domain.model.reference.Status;

import java.sql.Timestamp;
import java.util.UUID;

public record GameSaveSeason(
        UUID id,
        GameSave gameSave,
        String name,
        Status status,
        Integer year,
        Ranking ranking,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {

    /**
     * Retrieves the unique identifier (UUID) of the associated game save.
     *
     * @return the UUID of the game save
     */
    public UUID gameSaveId() {
        return gameSave.id();
    }

    /**
     * Retrieves the player ID as Long from the associated game save.
     *
     * @return the player ID as Long
     */
    public Long gameSavePlayerLongId() {
        return gameSave.playerId();
    }

    /**
     * Retrieves the unique identifier (UUID) of the game save player.
     *
     * @return the UUID of the game save player
     */
    public UUID gameSavePlayerUUID() {
        return gameSave.gameSavePlayerId();
    }

    /**
     * Retrieves the unique identifier (Integer) of the associated ranking.
     *
     * @return the Integer ID of the ranking
     */
    public Integer rankingId() {
        return ranking.id();
    }

}
