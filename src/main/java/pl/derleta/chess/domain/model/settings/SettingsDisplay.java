package pl.derleta.chess.domain.model.settings;

import pl.derleta.chess.domain.model.reference.Theme;
import pl.derleta.chess.domain.model.ModelData;

import java.sql.Timestamp;
import java.util.UUID;

public record SettingsDisplay(
        UUID id,
        Boolean autoChange,
        Theme theme,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {
}
