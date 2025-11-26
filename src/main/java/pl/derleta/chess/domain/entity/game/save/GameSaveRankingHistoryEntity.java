package pl.derleta.chess.domain.entity.game.save;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "game_save_ranking_history")
public class GameSaveRankingHistoryEntity implements EntityData {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "game_save_id", nullable = false)
    private UUID gameSaveId;

    @NotNull
    @Column(name = "player_id", nullable = false)
    private Long playerId;

    @NotNull
    @Column(name = "date", nullable = false)
    private Date date;

    @Column(name = "position")
    private Integer position;

    @ColumnDefault("500")
    @Column(name = "points")
    private Integer points;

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
