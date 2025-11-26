package pl.derleta.chess.domain.entity.temp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;

@Getter
@Setter
@Entity
@Table(name = "temp_global_ranking")
public class TempGlobalRankingEntity implements EntityData {

    @Id
    @Column(name = "player_id", nullable = false)
    private Long playerId;

    @NotNull
    @Column(name = "position", nullable = false)
    private Integer position;

    @NotNull
    @ColumnDefault("500")
    @Column(name = "points", nullable = false)
    private Integer points;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "actual_win_in_row", nullable = false)
    private Integer actualWinInRow;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "best_win_in_row", nullable = false)
    private Integer bestWinInRow;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "win_ratio", nullable = false)
    private Float winRatio;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "wins", nullable = false)
    private Integer wins;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "draws", nullable = false)
    private Integer draws;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "loses", nullable = false)
    private Integer loses;

}
