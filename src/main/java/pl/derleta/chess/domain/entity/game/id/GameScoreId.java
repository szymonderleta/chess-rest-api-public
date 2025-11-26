package pl.derleta.chess.domain.entity.game.id;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@EqualsAndHashCode
@Embeddable
public class GameScoreId implements Serializable {
    @Serial
    private static final long serialVersionUID = 1628784143701971390L;
    @NotNull
    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @NotNull
    @Column(name = "player_id", nullable = false)
    private UUID playerId;

}
