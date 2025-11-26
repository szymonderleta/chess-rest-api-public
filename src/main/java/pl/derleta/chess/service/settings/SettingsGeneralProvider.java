package pl.derleta.chess.service.settings;

import pl.derleta.chess.domain.model.settings.SettingsGeneral;

import java.util.UUID;


public interface SettingsGeneralProvider {

    SettingsGeneral findById(UUID gameSaveId);

}
