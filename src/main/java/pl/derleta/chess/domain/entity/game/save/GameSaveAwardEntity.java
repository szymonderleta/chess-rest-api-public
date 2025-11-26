package pl.derleta.chess.domain.entity.game.save;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.reference.AwardEntity;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "game_save_award")
public class GameSaveAwardEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "game_save_id", nullable = false)
    private UUID gameSaveId;

    @NotNull
    @Column(name = "season_id", nullable = false)
    private UUID seasonId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "award_id", referencedColumnName = "id", nullable = false)
    private AwardEntity award;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "best_game_save_player_id", referencedColumnName = "id")
    private GameSavePlayerEntity bestPlayer;

    @Column(name = "best_score")
    private Double bestScore;

    @Column(name = "player_score")
    private Double playerScore;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

}
