package pl.derleta.chess.domain.model.reference.achievement;

import pl.derleta.chess.domain.model.ModelData;

public record AchievementLevel(
        Integer id,
        Integer achievementId,
        Integer level,
        Integer value
) implements ModelData {
}
