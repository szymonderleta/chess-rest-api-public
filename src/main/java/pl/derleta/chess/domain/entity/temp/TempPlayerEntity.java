package pl.derleta.chess.domain.entity.temp;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.reference.GenderEntity;
import pl.derleta.chess.domain.entity.reference.nationality.NationalityEntity;

import java.sql.Date;

@Getter
@Setter
@Entity
@Table(name = "temp_player")
public class TempPlayerEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 50)
    @Column(name = "first_name", length = 50)
    private String firstName;

    @Size(max = 50)
    @Column(name = "last_name", length = 50)
    private String lastName;

    @Size(max = 50)
    @Column(name = "nick_name", length = 50)
    private String nickName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gender_id")
    private GenderEntity gender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nationality_id")
    private NationalityEntity nationality;

    @Column(name = "birth_date")
    private Date birthDate;

    @Column(name = "game_age")
    private Integer gameAge;

    @ColumnDefault("0")
    @Column(name = "is_human")
    private Boolean isHuman;

}
