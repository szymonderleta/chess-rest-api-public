package pl.derleta.chess.domain.response.game.save;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.domain.response.Response;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class GameSaveTrophyResponse extends RepresentationModel<GameSaveTrophyResponse> implements Response {

    private UUID id;
    private UUID gameSaveId;
    private Trophy trophy;
    private Integer bestPlace;
    private Integer times;
    private GameSaveSeasonResponse firstSeason;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
