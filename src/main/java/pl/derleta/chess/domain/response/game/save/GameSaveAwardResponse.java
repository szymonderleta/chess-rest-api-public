package pl.derleta.chess.domain.response.game.save;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.reference.Award;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.response.Response;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class GameSaveAwardResponse extends RepresentationModel<GameSaveAwardResponse> implements Response {

    private UUID id;
    private UUID gameSaveId;
    private UUID seasonId;
    private Award award;
    private GameSavePlayer bestPlayer;
    private Double bestScore;
    private Double playerScore;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
