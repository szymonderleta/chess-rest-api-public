package pl.derleta.chess.domain.entity.view.id;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@Embeddable
public class VPlayerAwardTrophyStatId implements Serializable {

    @Serial
    private static final long serialVersionUID = -7682074427119453893L;
    @NotNull
    @Column(name = "game_save_id", nullable = false)
    private UUID gameSaveId;

    @NotNull
    @Column(name = "season_id", nullable = false)
    private UUID seasonId;

    @NotNull
    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        VPlayerAwardTrophyStatId entity = (VPlayerAwardTrophyStatId) o;
        return Objects.equals(this.seasonId, entity.seasonId) &&
                Objects.equals(this.gameSaveId, entity.gameSaveId) &&
                Objects.equals(this.playerId, entity.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seasonId, gameSaveId, playerId);
    }

}
