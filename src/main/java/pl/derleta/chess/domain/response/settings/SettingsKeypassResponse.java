package pl.derleta.chess.domain.response.settings;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.dbenum.Keypass;
import pl.derleta.chess.domain.response.Response;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class SettingsKeypassResponse extends RepresentationModel<SettingsKeypassResponse> implements Response {

    private UUID id;
    private UUID gameSaveId;
    private Keypass keypass;
    private Boolean isActive;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
