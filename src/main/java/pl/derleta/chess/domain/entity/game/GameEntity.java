package pl.derleta.chess.domain.entity.game;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.reference.GameTypeEntity;
import pl.derleta.chess.domain.entity.reference.RulesEntity;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentEntity;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "game")
public class GameEntity implements EntityData {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @Size(max = 255)
    @Column(name = "name")
    private String name;

    @Column(name = "game_save_id")
    private UUID gameSaveId;

    @Column(name = "season_id")
    private UUID seasonId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "white_player_id", nullable = false)
    private GameSavePlayerEntity whitePlayer;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "black_player_id", nullable = false)
    private GameSavePlayerEntity blackPlayer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id")
    private StatusEntity status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rules_id")
    private RulesEntity rules;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_type_id", nullable = false)
    private GameTypeEntity gameType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id")
    private TournamentEntity tournament;

    @Column(name = "phase_id")
    private Integer phaseId;

    @Column(name = "group_id")
    private Integer groupId;

    @Column(name = "date")
    private Date date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "id", referencedColumnName = "game_id", insertable = false, updatable = false),
            @JoinColumn(name = "white_player_id", referencedColumnName = "player_id", insertable = false, updatable = false)
    })
    @NotFound(action = NotFoundAction.IGNORE)
    private GameScoreEntity whitePlayerScore;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "id", referencedColumnName = "game_id", insertable = false, updatable = false),
            @JoinColumn(name = "black_player_id", referencedColumnName = "player_id", insertable = false, updatable = false)
    })
    @NotFound(action = NotFoundAction.IGNORE)
    private GameScoreEntity blackPlayerScore;


    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

}
