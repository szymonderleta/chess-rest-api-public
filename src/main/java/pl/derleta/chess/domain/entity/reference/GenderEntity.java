package pl.derleta.chess.domain.entity.reference;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.EntityData;

@Getter
@Setter
@Entity
@Table(name = "ref_gender")
public class GenderEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Lob
    @Column(name = "name")
    private String name;

}
