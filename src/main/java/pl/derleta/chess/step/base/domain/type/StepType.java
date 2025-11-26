package pl.derleta.chess.step.base.domain.type;

import lombok.Getter;
import lombok.ToString;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;
import pl.derleta.chess.domain.model.reference.NextStep;


/**
 * Represents processor types linked to specific tables in the system.
 * Each type has a unique identifier corresponding to a database table.
 */
@Getter
@ToString
public enum StepType {
    CREATE_SEASON(1, "Step used for create new season.", 100),
    CLOSE_SEASON(2, "Step used for close current season.", 900),
    CREATE_PHASES(3, "Step used to create tournament phases.", 200),
    START_MONTH(4, "Step used for start next calendar month.", 250),
    UPDATE_PHASE(5, "Step used for update next tournament phase, that not first in month.", 300),
    START_EVENT(6, "Step used for marks start event day.", 400),
    PLAYER_GAME(7, "Step used for marks human player game.", 450),
    COMPLETE_EVENT(8, "Step used for finalize current event.", 500),
    CLOSE_PHASE(9, "Step used for close current tournament phase.", 600),
    CLOSE_TOURNAMENT(10, "Step used for closing current tournament.", 700),
    CLOSE_MONTH(11, "Step used for closing current month.", 800);


    private final int id;
    private final String description;
    private final Integer priority;

    StepType(int id, String description, Integer priority) {
        this.id = id;
        this.description = description;
        this.priority = priority;
    }

    public NextStep toNextStep() {
        return new NextStep(id, name(), description, priority);
    }

    public NextStepEntity toNextStepEntity() {
        NextStepEntity entity = new NextStepEntity();
        entity.setId(id);
        entity.setName(name());
        entity.setDescription(description);
        entity.setPriority(priority);
        return entity;
    }

}
