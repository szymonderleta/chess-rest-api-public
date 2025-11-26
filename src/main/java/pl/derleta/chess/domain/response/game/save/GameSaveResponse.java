package pl.derleta.chess.domain.response.game.save;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.response.Response;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class GameSaveResponse extends RepresentationModel<GameSaveResponse> implements Response {

    private UUID id;
    private String name;
    private UUID gameSavePlayerId;
    private Long playerId;
    private Status status;
    private Date currentGameDate;
    private Integer currentGameYear;
    private Integer currentGameMonth;
    private GameSaveStep gameSaveStep;
    private Float achievementProgress;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
