package pl.derleta.chess.service.settings;

import pl.derleta.chess.domain.model.settings.SettingsSound;

import java.util.UUID;


public interface SettingsSoundProvider {

    SettingsSound findById(UUID gameSaveId);

}
