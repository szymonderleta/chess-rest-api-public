package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.Trophy;

import java.sql.Timestamp;
import java.util.UUID;

/**
 * Represents a record for storing information about a game save trophy.
 *
 * @param id          The unique identifier of the trophy record.
 * @param gameSaveId  The unique identifier of the game save associated with this trophy.
 * @param trophy      The Trophy object representing the type of trophy.
 * @param bestPlace   The best place achieved by the player associated with this trophy.
 * @param times       The number of times the player has achieved this trophy.
 * @param firstSeason The first season in which the player achieved this trophy.
 * @param createdAt   The timestamp when this trophy record was created.
 * @param updatedAt   The timestamp when this trophy record was last updated.
 */
public record GameSaveTrophy(
        UUID id,
        UUID gameSaveId,
        Trophy trophy,
        Integer bestPlace,
        Integer times,
        GameSaveSeason firstSeason,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {

    /**
     * Creates a new GameSaveTrophy instance with the `times` field incremented by 1.
     *
     * @return A new GameSaveTrophy instance with the updated `times` field and `updatedAt` timestamp.
     */
    public GameSaveTrophy withIncrementedTimes() {
        var now = new Timestamp(System.currentTimeMillis());
        return new GameSaveTrophy(
                id, gameSaveId, trophy, bestPlace, times + 1, firstSeason, createdAt, now
        );
    }

    /**
     * Creates a new GameSaveTrophy instance with an updated best place and first season.
     *
     * @param newBestPlace The new best place achieved by the player.
     * @param firstSeason  The first season in which the new best place was achieved.
     * @return A new GameSaveTrophy instance with the updated `bestPlace`, `firstSeason`, and `updatedAt` timestamp.
     */
    public GameSaveTrophy withUpdatedBestPlace(final int newBestPlace, final GameSaveSeason firstSeason) {
        var now = new Timestamp(System.currentTimeMillis());
        return new GameSaveTrophy(
                id, gameSaveId, trophy, newBestPlace, 1, firstSeason, createdAt, now
        );
    }

}
