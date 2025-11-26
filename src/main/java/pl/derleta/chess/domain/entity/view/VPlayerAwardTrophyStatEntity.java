package pl.derleta.chess.domain.entity.view;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.view.id.VPlayerAwardTrophyStatId;

@Getter
@Setter
@Entity
@Immutable
@Table(name = "v_player_award_trophy_stats")
public class VPlayerAwardTrophyStatEntity implements EntityData {

    @EmbeddedId
    private VPlayerAwardTrophyStatId id;

    @Column(name = "total_awards")
    private Long totalAwards;

    @Column(name = "season_awards")
    private Long seasonAwards;

    @Column(name = "total_trophies")
    private Long totalTrophies;

    @Column(name = "season_trophies")
    private Long seasonTrophies;

}
