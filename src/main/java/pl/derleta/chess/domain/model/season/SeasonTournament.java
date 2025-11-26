package pl.derleta.chess.domain.model.season;

import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.util.StatusUtils;

import java.sql.Timestamp;
import java.util.UUID;

public record SeasonTournament(
        UUID id,
        String name,
        GameSave gameSave,
        GameSaveSeason season,
        Tournament tournament,
        Status status,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {

    /**
     * Creates a new instance of `SeasonTournament` with the status set to "in progress".
     * The `updatedAt` timestamp is set to the current system time.
     *
     * @return a new `SeasonTournament` instance with the "in progress" status
     */
    public SeasonTournament withInProgressStatus() {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return new SeasonTournament(
                id, name, gameSave, season, tournament,
                StatusUtils.IN_PROGRESS_STATUS, createdAt, now
        );
    }

    /**
     * Retrieves the integer ID of the tournament associated with this `SeasonTournament`.
     *
     * @return the integer ID of the tournament
     */
    public Integer tournamentId() {
        return tournament.id();
    }

}
