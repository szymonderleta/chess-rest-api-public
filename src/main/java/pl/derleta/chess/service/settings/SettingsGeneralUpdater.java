package pl.derleta.chess.service.settings;

import pl.derleta.chess.domain.model.settings.SettingsGeneral;
import pl.derleta.chess.domain.request.settings.SettingsGeneralRequest;

import java.util.UUID;


public interface SettingsGeneralUpdater {

    SettingsGeneral upset(SettingsGeneralRequest request, UUID gameSaveId);

}
