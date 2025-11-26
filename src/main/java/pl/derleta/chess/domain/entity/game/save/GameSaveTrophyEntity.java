package pl.derleta.chess.domain.entity.game.save;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.reference.TrophyEntity;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "game_save_trophy")
public class GameSaveTrophyEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "game_save_id", nullable = false)
    private UUID gameSaveId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trophy_id", nullable = false)
    private TrophyEntity trophy;

    @Column(name = "best_place")
    private Integer bestPlace;

    @ColumnDefault("1")
    @Column(name = "times")
    private Integer times;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "first_season_id")
    private GameSaveSeasonEntity firstSeason;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

}
