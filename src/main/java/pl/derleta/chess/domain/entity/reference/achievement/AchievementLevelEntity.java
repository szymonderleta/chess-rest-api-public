package pl.derleta.chess.domain.entity.reference.achievement;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.EntityData;

@Getter
@Setter
@Entity
@Table(name = "ref_achievement_level")
public class AchievementLevelEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "achievement_id", nullable = false)
    private Integer achievementId;

    @Column(name = "level")
    private Integer level;

    @Column(name = "value")
    private Integer value;

}
