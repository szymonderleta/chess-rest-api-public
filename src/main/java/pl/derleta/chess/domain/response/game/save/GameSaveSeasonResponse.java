package pl.derleta.chess.domain.response.game.save;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.reference.Ranking;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.response.Response;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class GameSaveSeasonResponse extends RepresentationModel<GameSaveSeasonResponse> implements Response {

    private UUID id;
    private GameSave gameSave;
    private String name;
    private Status status;
    private Integer year;
    private Ranking ranking;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
