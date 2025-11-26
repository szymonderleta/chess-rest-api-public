package pl.derleta.chess.domain.request.game.save;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import pl.derleta.chess.domain.request.Request;
import pl.derleta.chess.domain.request.settings.SettingsDisplayRequest;
import pl.derleta.chess.domain.request.settings.SettingsGeneralRequest;
import pl.derleta.chess.domain.request.settings.SettingsSoundRequest;

@Getter
@Builder
@ToString
public final class GameSaveCreateDataRequest implements Request {

    private String name;
    private UserDataRequest userData;
    private SettingsGeneralRequest settingsGeneral;
    private SettingsDisplayRequest settingsDisplay;
    private SettingsSoundRequest settingsSound;

}
