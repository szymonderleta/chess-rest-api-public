package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.ModelData;

import java.sql.Timestamp;
import java.util.UUID;

public record GameSaveAchievementCounter(
        Integer achievementId,
        UUID gameSaveId,
        Double value,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {
}
