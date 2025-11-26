package pl.derleta.chess.domain.request.settings;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import pl.derleta.chess.domain.request.Request;

@Getter
@Builder
@ToString
public final class SettingsSoundRequest implements Request {

    private Boolean muted;
    private Integer volumeMaster;
    private Integer volumeMusic;
    private Integer volumeEffects;

}
