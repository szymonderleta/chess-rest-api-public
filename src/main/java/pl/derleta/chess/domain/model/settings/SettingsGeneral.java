package pl.derleta.chess.domain.model.settings;

import pl.derleta.chess.domain.model.reference.Difficulty;
import pl.derleta.chess.domain.model.ModelData;

import java.sql.Timestamp;
import java.util.UUID;

public record SettingsGeneral(
        UUID id,
        Boolean autoPromotionQueen,
        Difficulty difficulty,
        Boolean bonusContent,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {
}
