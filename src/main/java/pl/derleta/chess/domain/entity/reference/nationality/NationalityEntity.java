package pl.derleta.chess.domain.entity.reference.nationality;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.EntityData;

@Getter
@Setter
@Entity
@Table(name = "ref_nationality")
public class NationalityEntity implements EntityData {
    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Lob
    @Column(name = "name")
    private String name;

    @Lob
    @Column(name = "code")
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id")
    private RegionEntity region;

}
