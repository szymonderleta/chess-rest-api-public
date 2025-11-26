package pl.derleta.chess.domain.request.settings;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import pl.derleta.chess.domain.model.dbenum.Keypass;
import pl.derleta.chess.domain.request.Request;

import java.util.UUID;

@Getter
@Builder
@ToString
public final class SettingsKeypassRequest implements Request {

    private final UUID id;
    private final Keypass keypass;
    private final Boolean isActive;

}
