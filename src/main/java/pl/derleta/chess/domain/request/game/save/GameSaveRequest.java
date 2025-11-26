package pl.derleta.chess.domain.request.game.save;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.request.Request;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@ToString
public final class GameSaveRequest implements Request {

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
