package pl.derleta.chess.domain.response.game;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.reference.GameTypeEntity;
import pl.derleta.chess.domain.entity.reference.RulesEntity;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentEntity;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.response.Response;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class GameResponse extends RepresentationModel<GameResponse> implements Response {

    private UUID id;
    private String name;
    private UUID gameSaveId;
    private UUID seasonId;
    private GameSavePlayerEntity whitePlayer;
    private GameSavePlayerEntity blackPlayer;
    private StatusEntity status;
    private RulesEntity rules;
    private GameTypeEntity gameType;
    private TournamentEntity tournament;
    private Integer phaseId;
    private Integer groupId;
    private Date date;
    private GameScore whitePlayerScore;
    private GameScore blackPlayerScore;
    private Timestamp updatedAt;
    private Timestamp createdAt;

}
