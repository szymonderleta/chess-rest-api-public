package pl.derleta.chess.domain.types;

import lombok.Getter;


/**
 * Enum representing different levels of priority.
 * Each priority level is associated with an identifier, a name, and a description.
 */
@Getter
public enum Priority {

    LOW_PRIORITY(1, "Low", "Low Priority"),
    NORMAL_PRIORITY(1, "Normal", "Normal Priority"),
    HIGH_PRIORITY(1, "High", "High Priority");

    Priority(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    private final int id;
    private final String name;
    private final String description;

}
