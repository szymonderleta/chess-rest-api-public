package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.reference.Award;
import pl.derleta.chess.domain.model.ModelData;

import java.sql.Timestamp;
import java.util.UUID;

public record GameSaveAward(
        UUID id,
        UUID gameSaveId,
        UUID seasonId,
        Award award,
        GameSavePlayer bestPlayer,
        Double bestScore,
        Double playerScore,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {
}
