package pl.derleta.chess.domain.entity.dbenum.game;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Getter
@Setter
@Entity
@Table(name = "enum_game_score_type")
public class GameScoreTypeEntity implements EntityData {
    @Id
    @Column(name = "id", nullable = false)
    private Byte id;

    @Size(max = 30)
    @NotNull
    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @Size(max = 100)
    @NotNull
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Size(max = 255)
    @Column(name = "description")
    private String description;

    @NotNull
    @Column(name = "points_white", nullable = false, precision = 3, scale = 1)
    private BigDecimal pointsWhite;

    @NotNull
    @Column(name = "points_black", nullable = false, precision = 3, scale = 1)
    private BigDecimal pointsBlack;

    @NotNull
    @Column(name = "sort_order", nullable = false)
    private Byte sortOrder;

    @ColumnDefault("1")
    @Column(name = "is_active")
    private Boolean isActive;

    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at")
    private Timestamp createdAt;

}
