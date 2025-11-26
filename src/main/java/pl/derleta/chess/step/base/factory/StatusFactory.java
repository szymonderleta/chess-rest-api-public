package pl.derleta.chess.step.base.factory;

import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.model.reference.Status;


/**
 * Utility factory for creating and exposing predefined {@code Status} and
 * {@code StatusEntity} instances used across the application.
 *
 * <p>This class is non-instantiable and contains only static members and
 * helper methods. Use the provided constants and {@code toEntity} method
 * to get shared instances.</p>
 */
public final class StatusFactory {

    /**
     * Private constructor to prevent instantiation.
     *
     * <p>This class is a static utility and should not be instantiated.
     * Keeping the constructor private enforces the utility pattern.</p>
     */
    private StatusFactory() {
    }

    public static final Status NOT_STARTED = new Status(1, "Not started",
            "Used to mark not started items, tasks, games, tournament, phases etc.");

    public static final Status IN_PROGRESS = new Status(2, "In progress",
            "Used to mark in progress items, tasks, games, tournament, phases etc.");

    public static final Status CANCELLED = new Status(3, "Cancelled",
            "Used to mark not started - as cancelled items, tasks, games, tournament, phases etc.");

    public static final Status FINISHED = new Status(4, "Finished",
            "Used to mark correct completed tasks, games, tournament, phases etc.");

    public static final Status CLOSED = new Status(5, "Closed",
            "Used to mark in progress but not finished - as closed tasks, games, tournament, phases etc.");

    @SuppressWarnings("unused")
    public static final StatusEntity NOT_STARTED_ENTITY = createEntity(NOT_STARTED);
    @SuppressWarnings("unused")
    public static final StatusEntity IN_PROGRESS_ENTITY = createEntity(IN_PROGRESS);
    @SuppressWarnings("unused")
    public static final StatusEntity CANCELLED_ENTITY = createEntity(CANCELLED);
    public static final StatusEntity FINISHED_ENTITY = createEntity(FINISHED);
    public static final StatusEntity CLOSED_ENTITY = createEntity(CLOSED);

    private static StatusEntity createEntity(Status status) {
        StatusEntity entity = new StatusEntity();
        entity.setId(status.id());
        entity.setName(status.name());
        entity.setDescription(status.description());
        return entity;
    }

}
