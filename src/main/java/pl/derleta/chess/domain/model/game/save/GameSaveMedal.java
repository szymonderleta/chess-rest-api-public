package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.domain.model.ModelData;

import java.sql.Timestamp;
import java.util.UUID;

public record GameSaveMedal(
        UUID id,
        UUID gameSaveId,
        UUID seasonId,
        Trophy trophy,
        GameSavePlayer gameSavePlayer,
        Long playerId,
        Integer position,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {
}
