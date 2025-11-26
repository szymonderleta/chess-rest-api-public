package pl.derleta.chess.domain.entity.reference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.EntityData;

@Getter
@Setter
@Entity
@Table(name = "ref_theme")
public class ThemeEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(max = 100)
    @Column(name = "name", length = 100)
    private String name;

}
