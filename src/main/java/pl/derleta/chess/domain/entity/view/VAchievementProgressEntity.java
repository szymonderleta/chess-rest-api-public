package pl.derleta.chess.domain.entity.view;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import pl.derleta.chess.domain.entity.EntityData;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Entity
@Immutable
@Table(name = "v_achievement_progress")
public class VAchievementProgressEntity implements EntityData {

    @Id
    @NotNull
    @Column(name = "game_save_id", nullable = false)
    private UUID gameSaveId;

    @Column(name = "total_points")
    private Integer totalPoints;

    @Column(name = "total_achievements")
    private Integer totalAchievements;

    @Column(name = "calculated_progress", precision = 5, scale = 2)
    private BigDecimal calculatedProgress;

}
