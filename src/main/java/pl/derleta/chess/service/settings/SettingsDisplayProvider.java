package pl.derleta.chess.service.settings;

import pl.derleta.chess.domain.model.settings.SettingsDisplay;

import java.util.UUID;


public interface SettingsDisplayProvider {

    SettingsDisplay findById(UUID gameSaveId);

}
