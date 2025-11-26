package pl.derleta.chess.domain.model.season;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.util.StatusUtils;

import java.sql.Timestamp;
import java.util.UUID;

public record SeasonPhaseGroup(
        UUID id,
        String name,
        SeasonTournamentPhase phase,
        Integer groupId,
        Status status,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {

    /**
     * Retrieves the game save associated with the current phase.
     *
     * @return the {@code GameSave} object associated with the phase
     */
    public GameSave gameSave() {
        return phase.gameSave();
    }

    /**
     * Retrieves the season associated with the current phase.
     *
     * @return the {@code GameSaveSeason} object associated with the phase
     */
    public GameSaveSeason season() {
        return phase.season();
    }

    /**
     * Retrieves the tournament associated with the current phase.
     *
     * @return the {@code SeasonTournament} object associated with the phase
     */
    public SeasonTournament tournament() {
        return phase.tournament();
    }

    /**
     * Creates a new instance of {@code SeasonPhaseGroup} with the status set to "IN_PROGRESS".
     * The updated timestamp is set to the current system time.
     *
     * @return a new {@code SeasonPhaseGroup} instance with the status "IN_PROGRESS"
     */
    public SeasonPhaseGroup withInProgressStatus() {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return new SeasonPhaseGroup(
                id, name, phase, groupId,
                StatusUtils.IN_PROGRESS_STATUS,
                createdAt, now
        );
    }

    /**
     * Creates a new instance of {@code SeasonPhaseGroup} with the status set to "FINISHED".
     * The updated timestamp is set to the current system time.
     *
     * @return a new {@code SeasonPhaseGroup} instance with the status "FINISHED"
     */
    public SeasonPhaseGroup withFinishedStatus() {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return new SeasonPhaseGroup(
                id, name, phase, groupId,
                StatusUtils.FINISHED,
                createdAt, now
        );
    }

    /**
     * Retrieves the name of the tournament associated with this phase group.
     *
     * @return the name of the tournament
     */
    public String getTournamentName() {
        return tournament().tournament().name();
    }

    /**
     * Retrieves the integer ID of the tournament associated with this phase group.
     *
     * @return the integer ID of the tournament
     */
    public Integer getTournamentIntId() {
        return tournament().tournament().id();
    }

    /**
     * Retrieves the name of the phase associated with this phase group.
     *
     * @return the name of the phase
     */
    public String getPhaseName() {
        return phase().name();
    }

    /**
     * Retrieves the integer ID of the phase associated with this phase group.
     *
     * @return the integer ID of the phase
     */
    public Integer getPhaseId() {
        return phase().phaseId();
    }

    /**
     * Retrieves the year of the season associated with this phase group.
     *
     * @return the year of the season
     */
    public Integer getSeasonYear() {
        return season().year();
    }

    /**
     * Retrieves the tournament object associated with this phase group.
     *
     * @return the {@code Tournament} object
     */
    public Tournament getTournament() {
        return tournament().tournament();
    }

    /**
     * Retrieves the unique identifier (UUID) of the game save associated with this phase group.
     *
     * @return the UUID of the game save
     */
    public UUID getGameSaveId() {
        return gameSave().id();
    }

    /**
     * Retrieves the unique identifier (UUID) of the season associated with this phase group.
     *
     * @return the UUID of the season
     */
    public UUID getSeasonId() {
        return season().id();
    }

}
