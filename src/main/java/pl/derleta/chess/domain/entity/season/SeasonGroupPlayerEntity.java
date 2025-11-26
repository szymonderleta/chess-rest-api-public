package pl.derleta.chess.domain.entity.season;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "season_group_player")
public class SeasonGroupPlayerEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_save_id", nullable = false)
    private GameSaveEntity gameSave;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "season_id", nullable = false)
    private GameSaveSeasonEntity season;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tournament_id", nullable = false)
    private SeasonTournamentEntity tournament;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "phase_id", nullable = false)
    private SeasonTournamentPhaseEntity phase;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private SeasonPhaseGroupEntity group;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_save_player_id", nullable = false)
    private GameSavePlayerEntity gameSavePlayer;

    @Lob
    @Column(name = "player_id")
    private Long playerId;

    @Column(name = "position")
    private Integer position;

    @ColumnDefault("0")
    @Column(name = "points")
    private Integer points;

    @ColumnDefault("0")
    @Column(name = "wins")
    private Integer wins;

    @ColumnDefault("0")
    @Column(name = "draws")
    private Integer draws;

    @ColumnDefault("0")
    @Column(name = "loses")
    private Integer loses;

    @ColumnDefault("0")
    @Column(name = "matches")
    private Integer matches;

    @Column(name = "pair_id")
    private Integer pairId;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

}
