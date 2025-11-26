package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.ChessTitle;
import pl.derleta.chess.domain.model.reference.Gender;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;
import pl.derleta.chess.domain.model.reference.player.PlayerCpu;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

public record GameSavePlayer(
        UUID id,
        UUID gameSaveId,
        Long playerId,
        String firstName,
        String lastName,
        String nickName,
        Gender gender,
        Nationality nationality,
        Date birthDate,
        Integer gameAge,
        Boolean isHuman,
        PlayerCpu cpu,
        List<ChessTitle> titles,
        GameSaveRankingGlobal rankingGlobal,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {

    /**
     * Generates a display name for the player.
     * <p>
     * If the player has a nickname, it is returned as the display name.
     * Otherwise, the display name is constructed using the player's first and last name.
     * </p>
     *
     * @return the display name of the player
     */
    public String displayName() {
        if (nickName != null) return nickName;
        return "%s %s".formatted(firstName, lastName);
    }

    /**
     * Represents a special "BYE" player used in scenarios where a player is not present.
     * <p>
     * This is a static instance of a `GameSavePlayer` with default or null values.
     * </p>
     */
    public static GameSavePlayer BYE_PLAYER = new GameSavePlayer(
            new UUID(0L, 0L), null, 0L, null, null,
            null, null, null, null, null,
            null, null, null, null, null, null);

    /**
     * Retrieves the global ranking position of the player.
     * <p>
     * If the player's global ranking is not available, a default value of 0 is returned.
     * </p>
     *
     * @return the global ranking position of the player, or 0 if unavailable
     */
    public Integer rankingGlobalPosition() {
        return rankingGlobal == null ? 0 : rankingGlobal.position();
    }

}
