package pl.derleta.chess.domain.entity.temp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.reference.tournament.PhaseTypeEntity;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentEntity;

@Getter
@Setter
@Entity
@Table(name = "temp_tournament_phases")
public class TempTournamentPhaseEntity {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tournament_id", nullable = false)
    private TournamentEntity tournament;

    @NotNull
    @Column(name = "phase_id", nullable = false)
    private Integer phaseId;

    @Size(max = 50)
    @NotNull
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Size(max = 255)
    @Column(name = "description")
    private String description;

    @Column(name = "groups_count")
    private Integer groupsCount;

    @Column(name = "group_size")
    private Integer groupSize;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id")
    private PhaseTypeEntity phaseType;

    @Column(name = "promotion_position")
    private Integer promotionPosition;

    @Column(name = "degradation_position")
    private Integer degradationPosition;

    @Column(name = "points_multiplier")
    private Double pointsMultiplier;

    @Column(name = "starting_month")
    private Integer startingMonth;

    @Column(name = "updated_at_month_start")
    private Boolean updatedAtMonthStart;

}
