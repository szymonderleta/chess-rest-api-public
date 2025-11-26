package pl.derleta.chess.domain.model.game;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.reference.GameType;
import pl.derleta.chess.domain.model.reference.Rules;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;

import java.util.UUID;

public record Game(
        java.util.UUID id,
        String name,
        java.util.UUID gameSaveId,
        java.util.UUID seasonId,
        GameSavePlayer whitePlayer,
        GameSavePlayer blackPlayer,
        Status status,
        Rules rules,
        GameType gameType,
        Tournament tournament,
        Integer phaseId,
        Integer groupId,
        Integer round,
        java.sql.Date date,
        GameScore whitePlayerScore,
        GameScore blackPlayerScore,
        java.sql.Timestamp updatedAt,
        java.sql.Timestamp createdAt
) implements ModelData {

    /**
     * Checks if the given player ID matches either the white or black player's ID.
     *
     * @param playerId the UUID of the player to check
     * @return {@code true} if the player ID matches the white or black player's ID, {@code false} otherwise
     */
    public boolean hasPlayer(UUID playerId) {
        return whitePlayerId().equals(playerId) || blackPlayerId().equals(playerId);
    }

    /**
     * Retrieves the unique identifier (UUID) of the white player.
     *
     * @return the UUID of the white player
     */
    public UUID whitePlayerId() {
        return whitePlayer.id();
    }

    /**
     * Retrieves the unique identifier (UUID) of the black player.
     *
     * @return the UUID of the black player
     */
    public UUID blackPlayerId() {
        return blackPlayer.id();
    }

    /**
     * Retrieves the integer ID of the tournament associated with the game.
     *
     * @return the integer ID of the tournament
     */
    public int tournamentId() {
        return tournament.id();
    }
}
