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
@Table(name = "enum_game_result")
public class GameResultEntity implements EntityData {
    @Id
    @Column(name = "id", nullable = false)
    private Byte id;

    @Size(max = 20)
    @NotNull
    @Column(name = "code", nullable = false, length = 20)
    private String code;

    @Size(max = 100)
    @NotNull
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotNull
    @Column(name = "points", nullable = false, precision = 3, scale = 1)
    private BigDecimal points;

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
