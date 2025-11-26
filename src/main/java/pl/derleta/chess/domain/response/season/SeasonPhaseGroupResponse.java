package pl.derleta.chess.domain.response.season;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.response.Response;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SeasonPhaseGroupResponse extends RepresentationModel<SeasonPhaseGroupResponse> implements Response {

    private UUID id;
    private String name;
    private GameSave gameSave;
    private GameSaveSeason season;
    private SeasonTournament tournament;
    private SeasonTournamentPhase phase;
    private Integer groupId;
    private Status status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
