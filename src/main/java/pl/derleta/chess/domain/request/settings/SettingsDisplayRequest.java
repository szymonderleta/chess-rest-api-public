package pl.derleta.chess.domain.request.settings;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import pl.derleta.chess.domain.model.reference.Theme;
import pl.derleta.chess.domain.request.Request;

@Getter
@Builder
@ToString
public final class SettingsDisplayRequest implements Request {

    private Boolean autoChange;
    private Theme theme;

}
