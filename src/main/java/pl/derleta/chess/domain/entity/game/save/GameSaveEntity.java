package pl.derleta.chess.domain.entity.game.save;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.UuidGenerator;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;
import pl.derleta.chess.domain.entity.reference.StatusEntity;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "game_save")
public class GameSaveEntity implements EntityData {

    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "id", nullable = false)
    private UUID id;

    @Size(max = 255)
    @NotNull
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Column(name = "game_save_player_id", nullable = false)
    private UUID gameSavePlayerId;

    @NotNull
    @Column(name = "player_id", nullable = false)
    private Long playerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id")
    private StatusEntity status;

    @NotNull
    @ColumnDefault("'2024-01-01'")
    @Column(name = "current_game_date", nullable = false)
    private Date currentGameDate;

    @ColumnDefault("2024")
    @Column(name = "current_game_year")
    private Integer currentGameYear;

    @ColumnDefault("0")
    @Column(name = "current_game_month")
    private Integer currentGameMonth;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "next_step_id")
    private GameSaveStepEntity gameSaveStep;

    @ColumnDefault("0")
    @Column(name = "achievement_progress")
    private Float achievementProgress;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

}
