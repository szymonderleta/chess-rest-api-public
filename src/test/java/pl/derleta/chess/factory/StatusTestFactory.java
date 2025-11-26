package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.model.reference.Status;

public class StatusTestFactory {

    public static StatusEntity createStatusEntityInProgress() {
        StatusEntity entity = new StatusEntity();
        entity.setId(1);
        entity.setName("In Progress");
        entity.setDescription("This item is currently in progress.");
        return entity;
    }

    public static StatusEntity createStatusEntityCompleted() {
        StatusEntity entity = new StatusEntity();
        entity.setId(2);
        entity.setName("Completed");
        entity.setDescription("This item has been completed.");
        return entity;
    }

    public static StatusEntity createStatusEntityCancelled() {
        StatusEntity entity = new StatusEntity();
        entity.setId(3);
        entity.setName("Cancelled");
        entity.setDescription("This item has been cancelled.");
        return entity;
    }

    public static Status createStatusNotStarted() {
        return new Status(
                1,
                "Not Started",
                "This item is not started."
        );
    }

    public static Status createStatusInProgress() {
        return new Status(
                1,
                "In Progress",
                "This item is currently in progress."
        );
    }

    public static Status createStatusCompleted() {
        return new Status(
                2,
                "Completed",
                "This item has been completed."
        );
    }

    public static Status createStatusCancelled() {
        return new Status(
                3,
                "Cancelled",
                "This item has been cancelled."
        );
    }

}