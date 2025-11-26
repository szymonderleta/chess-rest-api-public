package pl.derleta.chess.domain.model.view;

import pl.derleta.chess.domain.model.ModelData;

import java.math.BigDecimal;
import java.util.UUID;

public record VAchievementProgress(
        UUID gameSaveId,
        Integer totalPoints,
        Integer totalAchievements,
        BigDecimal calculatedProgress
) implements ModelData {
}
