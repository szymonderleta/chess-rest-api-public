package pl.derleta.chess.domain.response.game.save;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.reference.achievement.Achievement;
import pl.derleta.chess.domain.response.Response;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class GameSaveAchievementResponse extends RepresentationModel<GameSaveAchievementResponse> implements Response {

    private UUID gameSaveId;
    private Achievement achievement;
    private Double score;
    private Integer level;
    private Double toNextLevel;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
