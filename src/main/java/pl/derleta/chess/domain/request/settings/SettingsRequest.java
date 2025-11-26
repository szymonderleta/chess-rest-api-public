package pl.derleta.chess.domain.request.settings;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import pl.derleta.chess.domain.request.Request;

import java.util.UUID;

@Getter
@Builder
@ToString
public final class SettingsRequest implements Request {

    private UUID gameSaveId;
    private SettingsGeneralRequest general;
    private SettingsDisplayRequest display;
    private SettingsSoundRequest sound;

}
