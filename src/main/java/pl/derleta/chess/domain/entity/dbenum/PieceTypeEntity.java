package pl.derleta.chess.domain.entity.dbenum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.EntityData;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "enum_piece_type")
public class PieceTypeEntity implements EntityData {
    @Id
    @Column(name = "id", nullable = false)
    private Byte id;

    @NotNull
    @Column(name = "code", nullable = false)
    private Character code;

    @Size(max = 20)
    @NotNull
    @Column(name = "name", nullable = false, length = 20)
    private String name;

    @NotNull
    @Column(name = "value", nullable = false, precision = 4, scale = 1)
    private BigDecimal value;

    @NotNull
    @Column(name = "sort_order", nullable = false)
    private Byte sortOrder;

}
