package pl.derleta.chess.domain.entity.game.save;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "game_save_ranking_season")
public class GameSaveRankingSeasonEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "game_save_id", nullable = false)
    private UUID gameSaveId;

    @NotNull
    @Column(name = "ranking_id", nullable = false)
    private Integer rankingId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "game_save_id", referencedColumnName = "game_save_id", insertable = false, updatable = false),
            @JoinColumn(name = "game_save_player_id", referencedColumnName = "id", insertable = false, updatable = false)
    })
    private GameSavePlayerEntity gameSavePlayer;

    @Column(name = "position")
    private Integer position;

    @Column(name = "difference")
    private Integer difference;

    @ColumnDefault("500")
    @Column(name = "points")
    private Integer points;

    @ColumnDefault("0")
    @Column(name = "actual_win_in_row")
    private Integer actualWinInRow;

    @ColumnDefault("0")
    @Column(name = "best_win_in_row")
    private Integer bestWinInRow;

    @ColumnDefault("0")
    @Column(name = "win_ratio")
    private Float winRatio;

    @ColumnDefault("0")
    @Column(name = "wins")
    private Integer wins;

    @ColumnDefault("0")
    @Column(name = "draws")
    private Integer draws;

    @ColumnDefault("0")
    @Column(name = "loses")
    private Integer loses;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

}
