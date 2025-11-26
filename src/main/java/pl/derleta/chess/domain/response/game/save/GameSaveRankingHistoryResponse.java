package pl.derleta.chess.domain.response.game.save;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.response.Response;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class GameSaveRankingHistoryResponse extends RepresentationModel<GameSaveRankingHistoryResponse> implements Response {

    private UUID id;
    private UUID gameSaveId;
    private Long playerId;
    private Date date;
    private Integer position;
    private Integer points;
    private Float winRatio;
    private Integer wins;
    private Integer draws;
    private Integer loses;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
