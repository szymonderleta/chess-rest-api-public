package pl.derleta.chess.service.settings;

import pl.derleta.chess.domain.model.settings.Settings;

import java.util.UUID;


public interface SettingsProvider {

    Settings findByGameSaveId(UUID gameSaveId);

}
