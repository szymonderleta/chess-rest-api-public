package pl.derleta.chess.domain.entity.game.save;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "game_save_step")
public class GameSaveStepEntity implements EntityData {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "next_step_id", nullable = false)
    private NextStepEntity nextStep;

    @NotNull
    @Column(name = "game_save_id", nullable = false)
    private UUID gameSaveId;

    @NotNull
    @Column(name = "season_id", nullable = false)
    private UUID seasonId;

    @Column(name = "tournament_id")
    private UUID tournamentId;

    @Column(name = "phase_id")
    private UUID phaseId;

    @Column(name = "round")
    private Integer round;

    @NotNull
    @Column(name = "priority", nullable = false)
    private Integer priority;

    @NotNull
    @Column(name = "`order`", nullable = false)
    private Integer order;

    @Column(name = "date")
    private Date date;

    @Column(name = "completed")
    private Boolean completed;

    @Column(name = "created_at")
    private Timestamp createdAt;

    @Column(name = "updated_at")
    private Timestamp updatedAt;

}
