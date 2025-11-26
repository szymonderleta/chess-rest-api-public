package pl.derleta.chess.domain.model.settings;

import pl.derleta.chess.domain.model.ModelData;

import java.util.UUID;

public record Settings(
        UUID gameSaveId,
        SettingsGeneral general,
        SettingsDisplay display,
        SettingsSound sound
) implements ModelData {
}
