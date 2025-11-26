package pl.derleta.chess.domain.entity.reference.tournament;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.EntityData;

@Getter
@Setter
@Entity
@Table(name = "ref_tournament")
public class TournamentEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Column(name = "name", length = 50)
    private String name;

    @Size(max = 255)
    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_type_id")
    private TournamentTypeEntity type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_group_id")
    private TournamentGroupEntity group;

    @Column(name = "interval_years")
    private Integer intervalYears;

    @Column(name = "first_season")
    private Integer firstSeason;

}
