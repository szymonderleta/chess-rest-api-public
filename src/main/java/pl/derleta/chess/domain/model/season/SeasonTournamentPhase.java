package pl.derleta.chess.domain.model.season;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.model.reference.tournament.PhaseType;
import pl.derleta.chess.util.StatusUtils;

import java.sql.Timestamp;
import java.util.UUID;

public record SeasonTournamentPhase(
        UUID id,
        String name,
        GameSave gameSave,
        GameSaveSeason season,
        SeasonTournament tournament,
        Integer phaseId,
        Status status,
        Integer groupsCount,
        Integer groupsSize,
        PhaseType type,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {

    /**
     * Creates a new instance of {@code SeasonTournamentPhase} with the status set to "IN_PROGRESS".
     * The updated timestamp is set to the current system time.
     *
     * @return a new {@code SeasonTournamentPhase} instance with the status "IN_PROGRESS"
     */
    public SeasonTournamentPhase withInProgressStatus() {
        Timestamp updated = new Timestamp(System.currentTimeMillis());
        return new SeasonTournamentPhase(
                id, name, gameSave, season, tournament, phaseId,
                StatusUtils.IN_PROGRESS_STATUS,
                groupsCount, groupsSize, type, createdAt, updated
        );
    }

    /**
     * Creates a new instance of {@code SeasonTournamentPhase} with the status set to "FINISHED".
     * The updated timestamp is set to the current system time.
     *
     * @return a new {@code SeasonTournamentPhase} instance with the status "FINISHED"
     */
    public SeasonTournamentPhase withFinishedStatus() {
        Timestamp updated = new Timestamp(System.currentTimeMillis());
        return new SeasonTournamentPhase(
                id, name, gameSave, season, tournament, phaseId,
                StatusUtils.FINISHED,
                groupsCount, groupsSize, type, createdAt, updated
        );
    }

    /**
     * Retrieves the integer ID of the tournament associated with this phase.
     *
     * @return the integer ID of the tournament
     */
    public Integer getIntTournamentId() {
        return tournament().tournament().id();
    }

    /**
     * Retrieves the unique identifier (UUID) of the game save associated with this phase.
     *
     * @return the UUID of the game save
     */
    public UUID getGameSaveId() {
        return gameSave().id();
    }

    /**
     * Retrieves the unique identifier (UUID) of the season associated with this phase.
     *
     * @return the UUID of the season
     */
    public UUID getSeasonId() {
        return season().id();
    }

    /**
     * Retrieves the unique identifier (UUID) of the tournament associated with this phase.
     *
     * @return the UUID of the tournament
     */
    public UUID getTournamentId() {
        return tournament().id();
    }

    /**
     * Retrieves the year of the season associated with this phase.
     *
     * @return the year of the season
     */
    public Integer seasonYear() {
        return season().year();
    }

    /**
     * Retrieves the unique identifier (UUID) of the game save player associated with this phase.
     *
     * @return the UUID of the game save player
     */
    public UUID gameSavePlayerId() {
        return gameSave().gameSavePlayerId();
    }

}
