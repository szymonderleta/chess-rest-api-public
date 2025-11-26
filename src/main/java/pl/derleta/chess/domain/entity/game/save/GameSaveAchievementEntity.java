package pl.derleta.chess.domain.entity.game.save;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementEntity;
import pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementId;

import java.sql.Timestamp;

@Getter
@Setter
@Entity
@Table(name = "game_save_achievement")
public class GameSaveAchievementEntity implements EntityData {

    @EmbeddedId
    private GameSaveAchievementId id;

    @MapsId("achievementId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "achievement_id", nullable = false)
    private AchievementEntity achievement;

    @Column(name = "score")
    private Double score;

    @Column(name = "level")
    private Integer level;

    @Column(name = "to_next_level")
    private Double toNextLevel;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

}
