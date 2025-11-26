package pl.derleta.chess.service.settings;

import pl.derleta.chess.domain.model.settings.SettingsSound;
import pl.derleta.chess.domain.request.settings.SettingsSoundRequest;

import java.util.UUID;


public interface SettingsSoundUpdater {

    SettingsSound upset(SettingsSoundRequest request, UUID gameSaveId);

}
