package pl.derleta.chess.util;

import pl.derleta.chess.domain.model.reference.Status;

/**
 * Utility class for managing and accessing status-related constants and data.
 * <p>
 * This class provides a series of predefined status constants and utility data
 * related to the processing of statuses for items, tasks, games, tournaments, phases, and more.
 * It is designed to support various operations requiring static references to standardized status information.
 * <p>
 * The class is not meant to be instantiated.
 */
public final class StatusUtils {

    private StatusUtils() {
    }

    public static final int FINISHED_STATUS_ID = 4;
    public static final int[] UNFINISHED_STATUS_IDS = new int[]{1, 2};

    public static Status IN_PROGRESS_STATUS = new Status(
            2,
            "In progress",
            "Used to mark in progress items, tasks, games, tournament, phases etc."
    );

    public static final Status NOT_STARTED = new Status(
            1,
            "Not started",
            "Used to mark not started items, tasks, games, tournament, phases etc."
    );

    public static final Status INSUFFICIENT_PLAYERS = new Status(
            3,
            "Cancelled",
            "Used to mark not started - as cancelled items, tasks, games, tournament, phases etc."
    );

    public static final Status FINISHED = new Status(
            4,
            "Finished",
            "Used to mark correct completed tasks, games, tournament, phases etc."
    );

}
