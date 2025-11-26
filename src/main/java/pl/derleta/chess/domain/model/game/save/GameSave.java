package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.Status;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Month;
import java.util.UUID;

public record GameSave(
        UUID id,
        String name,
        UUID gameSavePlayerId,
        Long playerId,
        Status status,
        Date currentGameDate,
        Integer currentGameYear,
        Integer currentGameMonth,
        GameSaveStep gameSaveStep,
        Float achievementProgress,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {

    /**
     * Retrieves the tournament ID from the associated game save step.
     *
     * @return the UUID of the tournament
     */
    public UUID tournamentId() {
        return gameSaveStep.tournamentId();
    }

    /**
     * Retrieves the phase ID from the associated game save step.
     *
     * @return the UUID of the phase
     */
    public UUID phaseId() {
        return gameSaveStep.phaseId();
    }

    /**
     * Retrieves the season ID from the associated game save step.
     *
     * @return the UUID of the season
     */
    public UUID seasonId() {
        return gameSaveStep.seasonId();
    }

    /**
     * Retrieves the month of the game step date from the associated game save step.
     *
     * @return the month of the game step date as a {@link Month}
     */
    public Month gameStepMonth() {
        return gameSaveStep().date().toLocalDate().getMonth();
    }

}
