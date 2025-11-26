package pl.derleta.chess.domain.model.settings;

import pl.derleta.chess.domain.model.dbenum.Keypass;
import pl.derleta.chess.domain.model.ModelData;

import java.sql.Timestamp;
import java.util.UUID;

public record SettingsKeypass(
        UUID id,
        UUID gameSaveId,
        Keypass keypass,
        Boolean isActive,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {
}
