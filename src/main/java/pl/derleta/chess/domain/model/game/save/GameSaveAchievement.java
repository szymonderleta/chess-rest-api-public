package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.reference.achievement.Achievement;
import pl.derleta.chess.domain.model.ModelData;

import java.sql.Timestamp;
import java.util.UUID;

public record GameSaveAchievement(
        UUID gameSaveId,
        Achievement achievement,
        Double score,
        Integer level,
        Double toNextLevel,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {
}
