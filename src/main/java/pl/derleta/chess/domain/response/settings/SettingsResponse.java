package pl.derleta.chess.domain.response.settings;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.settings.SettingsDisplay;
import pl.derleta.chess.domain.model.settings.SettingsGeneral;
import pl.derleta.chess.domain.model.settings.SettingsSound;
import pl.derleta.chess.domain.response.Response;

import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class SettingsResponse extends RepresentationModel<SettingsResponse> implements Response {

    private UUID gameSaveId;
    private SettingsGeneral general;
    private SettingsDisplay display;
    private SettingsSound sound;

}
