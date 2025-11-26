package pl.derleta.chess.domain.entity.reference;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import pl.derleta.chess.domain.entity.EntityData;

@Getter
@Setter
@Entity
@Table(name = "ref_status")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
public class StatusEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(max = 100)
    @Column(name = "name", length = 100)
    private String name;

    @Size(max = 255)
    @Column(name = "description")
    private String description;

}
