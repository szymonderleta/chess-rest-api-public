package pl.derleta.chess.domain.entity.reference.player;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.EntityData;

@Getter
@Setter
@Entity
@Table(name = "ref_player_cpu")
public class PlayerCpuEntity implements EntityData {

    @Id
    @NotNull
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "total_points")
    private Integer totalPoints;

    @Column(name = "concentration")
    private Integer concentration;

    @Column(name = "`analyze`")
    private Integer analyze;

    @Column(name = "intelligence")
    private Integer intelligence;

    @Column(name = "reliability")
    private Integer reliability;

    @Column(name = "timing")
    private Integer timing;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subgroup_id")
    private PlayerCpuSubgroupEntity subgroup;

    @Column(name = "subgroup_position")
    private Integer subgroupPosition;

}
