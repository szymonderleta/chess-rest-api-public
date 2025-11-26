package pl.derleta.chess.domain.entity.view;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.reference.nationality.NationalityEntity;

import java.util.UUID;

@Getter
@Setter
@Entity
@Immutable
@Table(name = "v_nationality_counts")
public class VNationalityCountEntity implements EntityData {

    @Id
    @NotNull
    @Column(name = "nationality_id", nullable = false)
    private Integer nationalityId;

    @NotNull
    @Column(name = "game_save_id", nullable = false)
    private UUID gameSaveId;

    @ManyToOne
    @JoinColumn(name = "nationality_id", referencedColumnName = "id", insertable = false, updatable = false)
    private NationalityEntity nationality;

    @NotNull
    @Column(name = "counts", nullable = false)
    private Long counts;

}
