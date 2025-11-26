package pl.derleta.chess.domain.response.game.save;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.response.Response;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class GameSaveRankingGlobalResponse extends RepresentationModel<GameSaveRankingGlobalResponse> implements Response {

    private UUID id;
    private UUID gameSaveId;
    private GameSavePlayer gameSavePlayer;
    private Integer position;
    private Integer difference;
    private Integer points;
    private Integer actualWinInRow;
    private Integer bestWinInRow;
    private Float winRatio;
    private Integer wins;
    private Integer draws;
    private Integer loses;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
