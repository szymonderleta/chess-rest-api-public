package pl.derleta.chess.service.settings;

import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.request.game.save.GameSaveCreateDataRequest;
import pl.derleta.chess.domain.request.settings.SettingsRequest;

import java.util.UUID;


public interface SettingsUpdater {

    Settings update(SettingsRequest request);

    Settings create(GameSaveCreateDataRequest request, UUID gameSaveID);

}
