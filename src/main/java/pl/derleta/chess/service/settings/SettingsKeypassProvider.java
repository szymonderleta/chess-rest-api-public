package pl.derleta.chess.service.settings;

import pl.derleta.chess.domain.model.settings.SettingsKeypass;

import java.util.List;
import java.util.UUID;


public interface SettingsKeypassProvider {

    List<SettingsKeypass> findByGameSaveId(UUID gameSaveId);

}
