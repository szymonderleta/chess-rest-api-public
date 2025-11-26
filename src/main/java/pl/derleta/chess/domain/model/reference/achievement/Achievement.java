package pl.derleta.chess.domain.model.reference.achievement;

import pl.derleta.chess.domain.model.ModelData;

import java.util.Set;

public record Achievement(
        Integer id,
        String name,
        String description,
        AchievementType type,
        String iconUrl,
        Boolean isIncreasing,
        Set<AchievementLevel> levels
) implements ModelData {
}
