package pl.derleta.chess.domain.model.settings;

import pl.derleta.chess.domain.model.ModelData;

import java.sql.Timestamp;
import java.util.UUID;

public record SettingsSound(
        UUID id,
        Boolean muted,
        Integer volumeMaster,
        Integer volumeMusic,
        Integer volumeEffects,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {
}
