package pl.derleta.chess.domain.entity.game.save.id;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@Embeddable
public class GameSaveAchievementId implements Serializable {

    @Serial
    private static final long serialVersionUID = 7330423427796392077L;
    @NotNull
    @Column(name = "achievement_id", nullable = false)
    private Integer achievementId;
    @NotNull
    @Column(name = "game_save_id", nullable = false)
    private UUID gameSaveId;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        GameSaveAchievementId that = (GameSaveAchievementId) o;
        return achievementId.equals(that.achievementId) && gameSaveId.equals(that.gameSaveId);
    }

    @Override
    public int hashCode() {
        int result = achievementId.hashCode();
        result = 31 * result + gameSaveId.hashCode();
        return result;
    }

}
