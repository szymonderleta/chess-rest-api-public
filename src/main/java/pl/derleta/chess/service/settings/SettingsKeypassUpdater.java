package pl.derleta.chess.service.settings;

import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.domain.request.settings.SettingsKeypassRequest;

import java.util.List;
import java.util.UUID;


public interface SettingsKeypassUpdater {

    List<SettingsKeypass> saveOrUpdateList(UUID gameSaveId, List<SettingsKeypassRequest> keypassList);

}
