package pl.derleta.chess.domain.response.game.save;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.domain.response.Response;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class GameSaveMedalResponse extends RepresentationModel<GameSaveMedalResponse> implements Response {

    private UUID id;
    private UUID gameSaveId;
    private UUID seasonId;
    private Trophy trophy;
    private GameSavePlayer gameSavePlayer;
    private Long playerId;
    private Integer position;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
