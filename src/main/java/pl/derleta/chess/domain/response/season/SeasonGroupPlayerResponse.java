package pl.derleta.chess.domain.response.season;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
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
public class SeasonGroupPlayerResponse extends RepresentationModel<SeasonGroupPlayerResponse> implements Response {

    private UUID id;
    private GameSave gameSave;
    private GameSaveSeason season;
    private SeasonTournament tournament;
    private SeasonTournamentPhase phase;
    private SeasonPhaseGroup group;
    private GameSavePlayer gameSavePlayer;
    private Long playerId;
    private Integer position;
    private Integer points;
    private Integer wins;
    private Integer draws;
    private Integer loses;
    private Integer matches;
    private Integer pairId;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}
