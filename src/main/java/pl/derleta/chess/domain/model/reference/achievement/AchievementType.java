package pl.derleta.chess.domain.model.reference.achievement;

import pl.derleta.chess.domain.model.ModelData;

public record AchievementType(
        Integer id,
        String name,
        String description
) implements ModelData {
}
