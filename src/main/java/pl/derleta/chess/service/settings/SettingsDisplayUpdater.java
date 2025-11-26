package pl.derleta.chess.service.settings;

import pl.derleta.chess.domain.model.settings.SettingsDisplay;
import pl.derleta.chess.domain.request.settings.SettingsDisplayRequest;

import java.util.UUID;


public interface SettingsDisplayUpdater {

    SettingsDisplay upset(SettingsDisplayRequest request, UUID gameSaveId);

}
