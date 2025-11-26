package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.NextStep;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

public record GameSaveStep(
        UUID id,
        NextStep nextStep,
        UUID gameSaveId,
        UUID seasonId,
        UUID tournamentId,
        UUID phaseId,
        Integer round,
        Integer priority,
        Integer order,
        Date date,
        Boolean completed,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {
}
