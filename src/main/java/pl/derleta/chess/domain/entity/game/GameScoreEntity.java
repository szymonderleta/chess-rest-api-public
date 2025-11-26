package pl.derleta.chess.domain.entity.game;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.dbenum.game.GameResultEntity;
import pl.derleta.chess.domain.entity.dbenum.game.GameScoreTypeEntity;
import pl.derleta.chess.domain.entity.game.id.GameScoreId;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Getter
@Setter
@Entity
@Table(name = "game_score")
public class GameScoreEntity implements EntityData {

    @EmbeddedId
    private GameScoreId id;

    @ColumnDefault("1")
    @Column(name = "is_white")
    private Boolean isWhite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id")
    private GameScoreTypeEntity type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_id")
    private GameResultEntity result;

    @Column(name = "points", precision = 3, scale = 1)
    private BigDecimal points;

    @Column(name = "created_at")
    private Timestamp createdAt;

}
