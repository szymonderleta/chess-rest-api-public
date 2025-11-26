package pl.derleta.chess.domain.entity.game.save;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementCounterId;

import java.sql.Timestamp;

@Getter
@Setter
@Entity
@Table(name = "game_save_achievement_counter")
public class GameSaveAchievementCounterEntity implements EntityData {

    @EmbeddedId
    private GameSaveAchievementCounterId id;

    @Column(name = "value")
    private Double value;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

}
