package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.RankingData;
import pl.derleta.chess.domain.model.ModelData;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

public record GameSaveRankingHistory(
        UUID id,
        UUID gameSaveId,
        Long playerId,
        Date date,
        Integer position,
        Integer points,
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

}
