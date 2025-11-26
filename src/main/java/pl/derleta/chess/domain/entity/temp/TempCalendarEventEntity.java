package pl.derleta.chess.domain.entity.temp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "temp_calendar_event")
public class TempCalendarEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotNull
    @Column(name = "tournament_id", nullable = false)
    private Integer tournamentId;

    @NotNull
    @Column(name = "phase_id", nullable = false)
    private Integer phaseId;

    @NotNull
    @Column(name = "round", nullable = false)
    private Integer round;

    @NotNull
    @Column(name = "month", nullable = false)
    private Integer month;

    @NotNull
    @Column(name = "week", nullable = false)
    private Integer week;

    @NotNull
    @Column(name = "day_of_week", nullable = false)
    private Integer dayOfWeek;

}
