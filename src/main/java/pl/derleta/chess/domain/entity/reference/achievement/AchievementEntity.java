package pl.derleta.chess.domain.entity.reference.achievement;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "ref_achievement")
public class AchievementEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Lob
    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id")
    private AchievementTypeEntity type;

    @Lob
    @Column(name = "icon_url")
    private String iconUrl;

    @NotNull
    @ColumnDefault("1")
    @Column(name = "is_increasing", nullable = false)
    private Boolean isIncreasing = false;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "achievement_id", referencedColumnName = "id")
    private Set<AchievementLevelEntity> levels = new HashSet<>();

}
